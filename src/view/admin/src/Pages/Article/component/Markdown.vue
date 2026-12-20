<script lang='ts' setup>
import {onBeforeMount, onMounted, reactive, toRefs, watchEffect} from 'vue';
import {useStore} from '@/stores'
import {useRoute, useRouter} from 'vue-router';
import '@toast-ui/editor/dist/toastui-editor.css';
import 'prismjs/themes/prism.css';
import '@toast-ui/editor-plugin-code-syntax-highlight/dist/toastui-editor-plugin-code-syntax-highlight.css';
import codeSyntaxHighlight from '@toast-ui/editor-plugin-code-syntax-highlight';
import Prism from 'prismjs';
import 'prismjs/components/prism-clojure.js';
import Editor, {EditorCore, type EditorOptions} from '@toast-ui/editor';
import * as BlogApi from "@/api/BlogApi";
import {ElMessage} from "element-plus";

import {api} from "@/api";

/**
 * 仓库
 */
const store = useStore();
/**
 * 路由对象
 */
const route = useRoute();

/**
 * 路由实例
 */
const router = useRouter();
//console.log('1-开始创建组件-setup')
/**
 * 数据部分
 */
const data = reactive({})

onBeforeMount(() => {
  //console.log('2.组件挂载页面之前执行----onBeforeMount')
})

let currentArticle:any ;
let options: EditorOptions;
let editor: EditorCore;
onMounted(() => {
  // let articlerPath = route.query.articlerPath.replace("http://localhost:3800","");
  // let {data} = await this.$api.get(articlerPath);
  // viewer.invoke("setMarkdown", data);
  // // 请求评论 // 先不写
  // let articleId = this.$route.query.uuid;
  // this.comments = await getComments(articleId);
  options = reactive({
    el: document.querySelector(".viewer") as HTMLElement,
    previewStyle: 'vertical',
    height: '75vh',
    initialValue: '',
    theme: 'white',
    plugins: [[codeSyntaxHighlight, {highlighter: Prism}]]
  })
  editor = new Editor(options);
})


async function getOneMarkdown(id: any) {
  try {
    let {message, code, result} = await BlogApi.queryOneArticle(id);
    if (code != 200 || message != "SUCCESS" || !result) {
      ElMessage.error({
        message: "打开文章失败",
        type: "error",
      });
      return;
    }
    currentArticle = result;
    const dbContent = typeof result.content === 'string' ? result.content : '';
    if (dbContent.trim().length > 0) {
      editor.setMarkdown(dbContent);
      ElMessage.success({
        message: "打开文章成功",
        type: "success",
      });
      return;
    }
    const path = typeof result.articlePath === 'string' ? result.articlePath.trim() : '';
    if (path.length > 0) {
      let {data} = await api.get(path);
      editor.setMarkdown(typeof data === 'string' ? data : '');
      ElMessage.success({
        message: "打开文章成功",
        type: "success",
      });
    } else {
      editor.setMarkdown('');
      ElMessage.warning({
        message: "该文章暂无正文内容",
        type: "warning",
      });
    }
  } catch (err) {
    console.error("加载文章内容失败:", err);
    editor.setMarkdown('');
    ElMessage.error({
      message: "加载文章正文失败，请检查接口或文件路径",
      type: "error",
    });
  }
}

async function changeArticle() {
  if (!currentArticle) {
    ElMessage.error({
      message: "未获取到当前文章信息",
      type: "error",
    });
    return { code: 400, message: "FAIL" };
  }
  const markdown = editor.getMarkdown();
  currentArticle.content = markdown;
  const fileName = currentArticle.name || 'article.md';
  const file = new File([markdown], fileName, { type: "text/markdown" });
  return await BlogApi.updateOneArticle(currentArticle, file);
}


watchEffect(() => {
})
// 使用toRefs解构
// let { } = { ...toRefs(data) } 
defineExpose({
  ...toRefs(data),
  changeArticle,
  getOneMarkdown
})


</script>
<template>
  <div class="viewer"></div>
</template>

<style lang='scss' scoped>
// :deep(.toastui-editor-contents) {
//   font-size: 18px;
//   background: #ffffff;

//   h1,
//   h2,
//   h3,
//   h4,
//   h5,
//   h6 {
//     padding: 10px;
//     border-bottom: none;
//   }

//   pre {
//     margin: 0px;
//     padding: 12px;
//     background-color: transparent;
//   }

// }
</style>