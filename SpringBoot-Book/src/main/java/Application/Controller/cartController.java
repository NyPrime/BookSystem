package Application.Controller;

import Application.Pojo.Cart;
import Application.Pojo.Result.BookResult;
import Application.Service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "http://localhost:5173/")
public class cartController {
    @Autowired
    private CartService cartService;

    // 获取购物车列表
    @GetMapping("/getCartById")
    public BookResult getCart(@RequestParam int userID) {
        try {
            ArrayList<Cart> cartList = cartService.getCartByUserID(userID);
            // 若购物车为空，也返回成功（空列表是合法数据）
            return BookResult.success(cartList);
        } catch (Exception e) {
            // 捕获异常，返回服务器错误信息（避免直接暴露异常堆栈）
            return BookResult.serverError("获取购物车失败：" + e.getMessage());
        }
    }

    // 添加购物车
    @PostMapping("/insertCart/{userID}/{bookID}/{bookNumber}")
    public BookResult insertCart(
            @PathVariable int userID,
            @PathVariable int bookID,
            @PathVariable int bookNumber
    ) {
        try {
            int rows = cartService.InsertCart(userID, bookID, bookNumber);
            // 根据影响行数判断是否添加成功（rows>0表示成功）
            if (rows > 0) {
                return BookResult.success(rows); // 返回影响行数，便于前端确认
            } else {
                return BookResult.fail("添加购物车失败（可能商品已存在或参数错误）");
            }
        } catch (Exception e) {
            return BookResult.serverError("添加购物车失败：" + e.getMessage());
        }
    }

    // 商品数量加一
    @PutMapping("/incrementCart")
    public BookResult incrementCart(@RequestParam int userID, @RequestParam int bookID) {
        try {
            int rows = cartService.IncrementCart(userID, bookID);
            if (rows > 0) {
                return BookResult.success(rows);
            } else {
                return BookResult.fail("数量加一失败（可能商品不存在）");
            }
        } catch (Exception e) {
            return BookResult.serverError("数量加一失败：" + e.getMessage());
        }
    }

    // 商品数量减一
    @PutMapping("/decrementCart")
    public BookResult decrementCart(@RequestParam int userID, @RequestParam int bookID) {
        try {
            int rows = cartService.DecrementCart(userID, bookID);
            if (rows > 0) {
                return BookResult.success(rows);
            } else {
                return BookResult.fail("数量减一失败（可能商品不存在或数量已为0）");
            }
        } catch (Exception e) {
            return BookResult.serverError("数量减一失败：" + e.getMessage());
        }
    }

    // 删除单个商品
    @DeleteMapping("/deleteGood/{userID}/{bookID}")
    public BookResult deleteGood(
            @PathVariable int userID,
            @PathVariable int bookID
    ) {
        try {
            int rows = cartService.DeleteGood(userID, bookID);
            if (rows > 0) {
                return BookResult.success(); // 删除成功无需返回数据，简化响应
            } else {
                return BookResult.fail("删除商品失败（可能商品不存在）");
            }
        } catch (Exception e) {
            return BookResult.serverError("删除商品失败：" + e.getMessage());
        }
    }

    // 清空购物车
    @DeleteMapping("/deleteCart/{userID}")
    public BookResult deleteCart(@PathVariable int userID) {
        try {
            int rows = cartService.DeleteCart(userID);
            if (rows > 0) {
                return BookResult.success();
            } else {
                return BookResult.fail("清空购物车失败（可能购物车已为空）");
            }
        } catch (Exception e) {
            return BookResult.serverError("清空购物车失败：" + e.getMessage());
        }
    }
}