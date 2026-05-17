package Application.Service;
import Application.Pojo.Cart;
import java.util.ArrayList;

public interface CartService {
    public ArrayList<Cart> getCartByUserID(int userID);
    public int InsertCart(int userID, int bookID, int bookNumber);
    public int IncrementCart(int userID, int bookID);
    public int DecrementCart(int userID, int bookID);
    public int DeleteGood(int userID,int bookID);
    public int DeleteCart(int userID);
}
