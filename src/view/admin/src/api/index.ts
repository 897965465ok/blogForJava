import axios from 'axios'
// @ts-ignore
import Cookies from "js-cookie";


const api = axios.create({
    timeout: 10000,
    headers: {
        "Content-type": "application/json"
    },
})

// 优先读取 Vite 环境变量 VITE_API_BASE_URL，未配置时回退默认地址
const envBaseUrl = import.meta.env.VITE_API_BASE_URL;
if (envBaseUrl) {
    api.defaults.baseURL = envBaseUrl;
} else {
    api.defaults.baseURL = import.meta.env.MODE === "development"
        ? "http://localhost:8888"
        : window.location.origin;
}

const NOT_LOGIN_CODES = new Set([11011, 11012, 11013, 11014, 11015, 11016, 20010]);

api.interceptors.response.use((response) => {
        const {status, data} = response;
        if (status === 200 && data && NOT_LOGIN_CODES.has(Number(data.code))) {
            Cookies.remove("token");
            if (window.location.hash !== "#/login") {
                window.location.hash = "#/login";
            }
            return Promise.reject(new Error(data.message || "未登录或登录已过期"));
        }
        return response;
    },
    (error) => {
        return Promise.reject(error);
    })

api.interceptors.request.use((config: any) => {
    const token = Cookies.get("token");
    if (token) {
        config.headers.token = token;
    } else {
        delete config.headers.token;
    }
    return config;
}, (error) => {
    return Promise.reject(error);
});


export {api}
