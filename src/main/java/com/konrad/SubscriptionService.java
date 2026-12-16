package com.konrad;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SubscriptionService {

    public BigDecimal calculateMonthlyTotal(List<Subscription> subscription){
        BigDecimal total = BigDecimal.ZERO;

        for(Subscription sub : subscription){
            if(!sub.isIs_active()){
                continue;
            }
            BigDecimal monthlyCost;

            switch (sub.getBillingCycle()){
                case "MONTHLY":
                    monthlyCost = sub.getAmount();
                    break;
                case "YEARLY":
                    monthlyCost = sub.getAmount().divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
                    break;
                case "WEEKLY":
                    monthlyCost = sub.getAmount().multiply(new BigDecimal("4.33"));
                    break;
                default:
                    monthlyCost = BigDecimal.ZERO;
                    break;
            }
            total = total.add(monthlyCost);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
    public BigDecimal calculateYearlyTotal(List<Subscription> subscriptions){
        return calculateMonthlyTotal(subscriptions).multiply(new BigDecimal("12"));
    }

    public List<Subscription> getUpcomingPayments(List<Subscription> subscriptions, int daysAhead){
        List<Subscription> upcoming = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate limitDate = today.plusDays(daysAhead);

        for(Subscription sub : subscriptions){
            if(!sub.isIs_active()){
                continue;
            }
            LocalDate paymentDate = sub.getNextPaymentDate();

            if(!paymentDate.isBefore(today) && !paymentDate.isAfter(limitDate)){
                upcoming.add(sub);
            }
        }
        return upcoming;
    }

    public void validate(Subscription sub){
        if(sub.getName() == null || sub.getName().isBlank()){
            throw new IllegalArgumentException("Nazwa subskrypcji nie może być pusta!");
        }
        if(sub.getAmount() == null || sub.getAmount().compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Kwota musi być większa od 0!");
        }
        if(sub.getNextPaymentDate() == null){
            throw new IllegalArgumentException("Data następnej płatności jest wymagana!");
        }
        if(sub.getCategory().isBlank()){
            throw new IllegalArgumentException("Kategoria musi być podana!");
        }
    }

    public void updateOverdueDates(List<Subscription> subscriptions, SubscriptionDAO dao){
        LocalDate today = LocalDate.now();

        for (Subscription sub : subscriptions){
            if(!sub.isIs_active() || sub.getNextPaymentDate() == null){
                continue;
            }
            LocalDate date = sub.getNextPaymentDate();
            boolean updated = false;

            while(date.isBefore(today)){
                if("YEARLY".equalsIgnoreCase(sub.getBillingCycle())){
                    date = date.plusYears(1);
                }else{
                    date = date.plusMonths(1);
                }
                updated = true;
            }
            if(updated){
                sub.setNextPaymentDate(date);
                dao.updateNextPaymentDate(sub.getId(), date);
            }
        }

    }
}
