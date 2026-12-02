package  com.dxand3r.e_commerce.Exception;

public class ProductNotFoundException extends RuntimeException {
    
    public ProductNotFoundException (String message){
        super(message);
    }
}
