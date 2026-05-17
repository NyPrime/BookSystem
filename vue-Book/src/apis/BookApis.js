import httpInstance from '@/utils/https'; // 导入你的axios封装实例

//获取所有图书
export const getAllBooks = () => {
    return httpInstance({
        url: '/book/getAllBooks',
        method: 'get'
    })
}

//获取图书详情
export const getBookById = (bookID) => {
    return httpInstance({
        url: '/book/getBookById',
        method: 'get',
        params: {
            bookID
        }
    })
}