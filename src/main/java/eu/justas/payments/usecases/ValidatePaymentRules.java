package eu.justas.payments.usecases;

import eu.justas.payments.domain.Payment;
import eu.justas.payments.domain.ValidatablePayment;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.core.RuleBuilder;
import org.springframework.util.StringUtils;

public class ValidatePaymentRules {

    public Rules defineRules(ValidatablePayment validatablePayment) {
        Rule positiveAmount = new RuleBuilder()
                .name("Positive amount")
                .description("Amount must be positive")
                .when(facts -> Boolean.FALSE.equals(facts.get("amountPositive")))
                .then(facts -> {
                    validatablePayment.setValid(false);
                    validatablePayment.setError(validatablePayment.getError() + "Amount must be positive. ");
                })
                .build();

        Rule type1 = new RuleBuilder()
                .name("TYPE1 for EUR payments")
                .description("TYPE1 is only applicable for EUR payments")
                .when(facts -> "TYPE1".equals(facts.get("type")) && !"EUR".equals(facts.get("currency")))
                .then(facts -> {
                    validatablePayment.setValid(false);
                    validatablePayment.setError(validatablePayment.getError() + "TYPE1 is only applicable for EUR payments. ");
                })
                .build();

        Rule type2 = new RuleBuilder()
                .name("TYPE2 for USD payments")
                .description("TYPE2 is only applicable for USD payments")
                .when(facts -> "TYPE2".equals(facts.get("type")) && !"USD".equals(facts.get("currency")))
                .then(facts -> {
                    validatablePayment.setValid(false);
                    validatablePayment.setError(validatablePayment.getError() + "TYPE2 is only applicable for USD payments. ");
                })
                .build();

        Rule type1Details = new RuleBuilder()
                .name("TYPE1 details field")
                .description("TYPE1 has additional field 'details' (text) which is mandatory")
                .when(facts -> "TYPE1".equals(facts.get("type")) && !StringUtils.hasLength(facts.<String>get("details")))
                .then(facts -> {
                    validatablePayment.setValid(false);
                    validatablePayment.setError(validatablePayment.getError() + "TYPE1 has additional field 'details' (text) which is mandatory. ");
                })
                .build();


        Rules rules = new Rules();
        rules.register(positiveAmount);
        rules.register(type1);
        rules.register(type2);
        rules.register(type1Details);
        return rules;
    }


    public Facts defineFacts(Payment payment, ValidatablePayment validatablePayment) {
        Facts facts = new Facts();
        putIfPresent(facts, "amount", payment.getAmount());
        putIfPresent(facts, "amountPositive", validatablePayment.isAmountPositive());
        putIfPresent(facts, "currency", payment.getCurrency());
        putIfPresent(facts, "type", payment.getType() == null ? null : payment.getType().toString());
        putIfPresent(facts, "details", payment.getDetails());
        return facts;
    }

    // easy-rules 4 rejects null fact values; an absent fact reads back as null
    private static void putIfPresent(Facts facts, String name, Object value) {
        if (value != null) {
            facts.put(name, value);
        }
    }
}
