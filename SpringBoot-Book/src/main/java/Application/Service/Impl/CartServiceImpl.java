package Application.Service.Impl;

import Application.Mapper.CartMapper;
import Application.Pojo.Cart;
import Application.Service.CartService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CartServiceImpl implements CartService {

    @Resource
    private final CartMapper cartMapper;

    public CartServiceImpl(CartMapper cartMapper) {
        this.cartMapper = cartMapper;
    }

    @Override
    public ArrayList<Cart> getCartByUserID(int userID) {
        return cartMapper.getCartByUserID(userID);
    }

    @Override
    public int InsertCart(int userID, int bookID, int bookNumber) {
        int Count = cartMapper.InsertCart(userID, bookID,bookNumber);
        if (Count > 0){
            System.out.println("插入成功，" + Count + "行受到影响");
            return Count;
        } else {
            System.out.println("插入失败");
            return Count;
        }

    }

    @Override
    public int IncrementCart(int userID, int bookID) {
        int Count = cartMapper.IncrementCart(userID, bookID);
        if (Count > 0){
            System.out.println("更新成功，" + Count + "行受到影响");
            return Count;
        } else {
            System.out.println("更新失败");
            return Count;
        }
    }

    @Override
    public int DecrementCart(int userID, int bookID) {
        int Count = cartMapper.DecrementCart(userID, bookID);
        if (Count > 0){
            System.out.println("更新成功，" + Count + "行受到影响");
            return Count;
        } else {
            System.out.println("更新失败");
            return Count;
        }
    }

    @Override
    public int DeleteGood(int userID, int bookID) {
        int Count = cartMapper.DeleteGood(userID, bookID);
        if (Count > 0){
            System.out.println("删除成功，" + Count + "行受到影响");
            return Count;
        } else {
            System.out.println("删除失败");
            return Count;
        }
    }

    @Override
    public int DeleteCart(int userID) {
        int Count = cartMapper.DeleteCart(userID);
        if (Count > 0){
            System.out.println("删除成功，" + Count + "行受到影响");
            return Count;
        } else {
            System.out.println("删除失败");
            return Count;
        }
    }
}
