import { api } from "@/api/index";
import qs from "qs";

export const getArticle = async (offset: any, limit: any) => {
  let { data } = await api.get("v1/queryManyArticle", {
    params: { offset: offset, limit: limit },
  });
  return data;
};

export const deleteArticle = async (id: any) => {
  let { data } = await api.post("v1/deleteManyArticle", null, {
    params: { id: id.join(",") },
  });

  return data;
};

export const readArticler = async (uuid: any) => {
  return await api.get("v1/watchnumber", {
    params: {
      uuid,
    },
  });
};
export const queryArticleTableHeader = async () => {
  let response = await api.get("v1/queryArticleTableHeader");
  const headerMap = response.data.result;
  // 将对象 { id: "文章编号", ... } 转为数组 [{ prop: "id", label: "文章编号" }, ...]
  return Object.entries(headerMap || {}).map(([key, value]) => ({
    prop: key,
    label: value,
  }));
};

// 注意：后端当前未实现 v1/comment 接口，调用前需在后端补齐对应 Controller/Service
export const comment = async (
  articleId: any,
  content: any,
  replyArticle: any,
  userName: any
) => {
  console.log(articleId, content, replyArticle, userName);
  return await api.post(
    "v1/comment",
    qs.stringify({
      articleId,
      content,
      replyArticle,
      userName,
    })
  );
};

// 注意：后端当前未实现 v1/comment 接口，调用前需在后端补齐对应 Controller/Service
export const getComments = async (articleId: any) => {
  let { data: comment } = await api.get("v1/comment", {
    params: { articleId },
  });
  // 如果有评论
  if (Array.isArray(comment.result)) {
    return comment.result.map((father: { Replys: any[]; UUID: any }) => {
      if (Array.isArray(father.Replys)) {
        father.Replys.map((item: { leave: any }) => {
          item.leave = father.UUID;
          return item;
        });
      }
      return father;
    });
  } else {
    return [];
  }
};
export const like = async (articleId: any) => {
  return await api.get("/v1/favor", {
    params: {
      articleId,
    },
  });
};

export const queryOneArticle = async (id: Array<number>) => {
  let { data } = await api.get("v1/queryOneArticle", {
    params: { id: id.join(",") },
  });
  return data;
};

export const createArticle = async (from: any) => {
  let response = await api.post("v1/addOneArticle", from, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
  return response.data;
};

export const updateOneArticle = async (article: any, file: File) => {
  const formData = new FormData();
  formData.append("article", JSON.stringify(article));
  formData.append("file", file);
  // 使用 Axios 发送请求
  let response = await api.post("/v1/updateOneArticle", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });
  return response.data;
};

export const batchAddArticles = async (files: File[], onProgress?: (pct: number) => void) => {
  const formData = new FormData();
  files.forEach(file => formData.append("files", file));
  let response = await api.post("/v1/batchAddArticles", formData, {
    headers: { "Content-Type": "multipart/form-data" },
    timeout: 120000,
    onUploadProgress: (e) => {
      if (e.total && onProgress) {
        onProgress(Math.round((e.loaded / e.total) * 100))
      }
    },
  });
  return response.data;
};

export const uploadSingleArticle = async (tag: string, file: File, onProgress?: (pct: number) => void) => {
  const form = new FormData();
  form.append("tag", tag);
  form.append("file", file);
  let response = await api.post("v1/addOneArticle", form, {
    headers: { "Content-Type": "multipart/form-data" },
    onUploadProgress: (e) => {
      if (e.total && onProgress) {
        onProgress(Math.round((e.loaded / e.total) * 100))
      }
    },
  });
  return response.data;
};
