package server.core.export;

public class ExportException extends Exception {
    public ExportException(String msg) { super(msg); }
    public ExportException(String msg, Throwable cause) { super(msg, cause); }
}