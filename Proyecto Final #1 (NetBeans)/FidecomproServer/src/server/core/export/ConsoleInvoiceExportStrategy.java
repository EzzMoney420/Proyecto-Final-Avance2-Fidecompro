package server.core.export;

import common.model.Invoice;
import java.io.File;

public class ConsoleInvoiceExportStrategy extends BaseInvoiceExportStrategy {

    @Override
    public File export(Invoice invoice, String path) throws ExportException {
        System.out.println(buildHeader(invoice));
        System.out.println(buildLines(invoice));
        System.out.println(buildTotals(invoice));
        return new File(path == null ? "CONSOLE_OUTPUT" : path);
    }
}
