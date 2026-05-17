import httpInstance from "@/utils/https";

export const login = ({ userID, userPassword }) => {
    return httpInstance({
        url: '/userLogin',
        method: 'POST',
        data: {
            userID,
            userPassword,
        }
    })
}