import { getAllBooks, getBookById } from '@/apis/BookApis';
import { defineStore } from "pinia";
import { ref, computed } from "vue";

export const useBookStore = defineStore('book', () => {
  
  // 所有图书列表
  const bookList = ref([]);
  // 单个图书
  const currentBook = ref(null);
  
  // 加载所有图书
  const GetAllBooks = async () => {
    try {
      const res = await getAllBooks();
      bookList.value = res.data;
      console.log('图书加载成功', bookList.value);
    } catch (error) {
      console.log('图书加载失败', error);
    }
  }

  // 加载单本图书（异步）
  const GetBookById = async (id) => {
    try {
      const res = await getBookById(id);
      currentBook.value = res.data || null;
      console.log(`ID为${id}的图书加载成功`, currentBook.value);
      return currentBook.value;
    } catch (error) {
      console.log('图书加载失败', error);
      return null;
    }
  }

  // 用于模板中直接获取，避免异步延迟问题
  const getBookByIdSync = (id) => {
    // 从已加载的图书列表中查找
    const book = bookList.value.find(book => book.bookID === id);
    // 返回图书信息或默认值（防止页面报错）
    return book || {
      bookID: id,
      bookName: '未知图书',
      bookAuthor: '未知作者',
      bookPrice: 0,
      bookImgUrl: '@/assets/images/none.png', // 建议放置默认封面图
      bookType: ''
    };
  }

  // 订单金额计算（保持原样）
  const orderSummary = computed(() => {
    // 注意：这里的selectedGoods和paymentMethod需要在使用时确保已定义
    const totalPrice = selectedGoods.value.reduce((sum, item) => {
      const price = getBookPrice(item.bookID);
      return sum + (item.bookNumber * price);
    }, 0);
    
    const postFee = totalPrice >= 99 ? 0 : 10;
    const totalPayPrice = totalPrice + postFee + (paymentMethod.value === 'offline' ? 5 : 0);
    
    return {
      goodsCount: selectedGoods.value.reduce((count, item) => count + item.bookNumber, 0),
      totalPrice,
      postFee,
      totalPayPrice
    };
  });


  return {
    bookList,
    currentBook,
    orderSummary,
    GetAllBooks,
    GetBookById,
    getBookByIdSync // 导出新增的同步查询方法
  }

})
