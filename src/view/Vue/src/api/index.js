import axios from "axios";

const api = axios.create({
  timeout: "10000"
});

// 环境的切换
if (process.env.NODE_ENV === "development") {
  api.defaults.baseURL = "http://localhost:8888";
} else {
  api.defaults.baseURL = window.location.origin;
}

api.interceptors.response.use(
  config => {
    let {status, data} = config;
    switch (status) {
      case 200: {
        if (data.code == 200) {
          return config;
        }
      }
      case 400: {
        return config;
      }
      case 500: {
        return config;
      }
      case 302: {
        return config;
      }
      default: {
        return config;
      }
    }
  },
  error => {
    return Promise.reject(error);
  }
);

api.interceptors.request.use(
  config => {
    config.headers.authorization = window.localStorage.getItem("authorization"); //将token放到请求头发送给服务器
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

export {api};
