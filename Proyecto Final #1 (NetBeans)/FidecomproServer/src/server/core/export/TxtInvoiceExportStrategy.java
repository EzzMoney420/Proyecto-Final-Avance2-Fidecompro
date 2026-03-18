package server.core.export;

import common.model.Invoice;

import java.io.File;
import java.io.FileWriter;

public class TxtInvoiceExportStrategy extends BaseInvoiceExportStrategy {

    @Override
    public File export(Invoice invoice, String path) throws ExportException {
        try {
            File f = new File(path);
            if (f.getParentFile() != null) f.getParentFile().mkdirs();

            try (FileWriter w = new FileWriter(f)) {
                w.write(buildHeader(invoice));
                w.write(buildLines(invoice));
                w.write(buildTotals(invoice));
            }
            return f;
        } catch (Exception e) {
            throw new ExportException("Error exportando TXT: " + e.getMessage(), e);
        }
    }
}
