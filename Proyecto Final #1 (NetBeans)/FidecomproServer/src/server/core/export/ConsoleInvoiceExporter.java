package server.core.export;

import common.model.Invoice;
import java.io.File;

public class ConsoleInvoiceExporter extends BaseInvoiceExporter {

    @Override
    public File export(Invoice invoice, String path) throws ExportException {
        System.out.println(header(invoice));
        System.out.println(lines(invoice));
        System.out.println(totals(invoice));
        return new File("CONSOLE_OUTPUT");
    }
}