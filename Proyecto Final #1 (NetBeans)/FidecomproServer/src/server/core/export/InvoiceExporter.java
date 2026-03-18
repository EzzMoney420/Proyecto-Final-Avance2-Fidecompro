package server.core.export;

import common.model.Invoice;
import java.io.File;

public interface InvoiceExporter {
    File export(Invoice invoice, String path) throws ExportException;
}