package server.core.export;

import common.model.Invoice;
import java.io.File;
import java.io.FileWriter;

public class TxtInvoiceExporter extends BaseInvoiceExporter {

    @Override
    public File export(Invoice invoice, String path) throws ExportException {
        try {
            File f = new File(path);
            if (f.getParentFile() != null) f.getParentFile().mkdirs();

            try (FileWriter w = new FileWriter(f)) {
                w.write(header(invoice));
                w.write(lines(invoice));
                w.write(totals(invoice));
            }
            return f;
        } catch (Exception e) {
            throw new ExportException("Error exportando TXT", e);
        }
    }
}