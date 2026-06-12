package br.com.zenon.fraud;

import br.com.zenon.fraud.TransactionReport.Statistics;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {
    void main(String[] args) {

        String language = (args.length > 0 ? args[0] : "pt");

        Locale locale = Locale.of(language);
        NumberFormat integerInstance = NumberFormat.getIntegerInstance(locale);
        NumberFormat currencyInstance = DecimalFormat.getCurrencyInstance(locale);
        currencyInstance.setCurrency(Currency.getInstance("USD"));

        var transactionReport = new TransactionReport();
        Statistics statistics = transactionReport.generateReport("data/PS_20174392719_1491204439457_log.csv");

        String fmtTotalTransaction = integerInstance.format(statistics.totalTransactions());
        String fmtTotalFrauds = integerInstance.format(statistics.totalFrauds());
        String fmtTotalAmount = currencyInstance.format(statistics.totalAmount());

        ResourceBundle bundle = ResourceBundle.getBundle("report", locale);
        String msgTotalTransactions = bundle.getString("label.total.transactions");
        String msgTotalFrauds = bundle.getString("label.total.frauds");
        String msgTotalAmount = bundle.getString("label.total.amount");

        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(
                        msgTotalTransactions, fmtTotalTransaction,
                        msgTotalFrauds, fmtTotalFrauds,
                        msgTotalAmount, fmtTotalAmount
                )
        );
    }
}
