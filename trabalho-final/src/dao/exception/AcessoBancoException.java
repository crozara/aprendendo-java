package dao.exception;

public class AcessoBancoException extends RuntimeException{

    public AcessoBancoException(String msg){
        super(msg);
    }

    public AcessoBancoException(String msg, Throwable causa) {
        super(msg, causa);
    }
    
}
