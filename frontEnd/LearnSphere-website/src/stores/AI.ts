import type { ChatHistory, Question } from "@/types/AI";
import type { PageResult } from "@/types/Common";
import { defineStore } from "pinia";
import { ref } from "vue";

export const useAIStore=defineStore('ai',()=>{

  //用户当前的问题
  const question=ref<Question>({
    prompt:'',
  })
  //当前选中的会话id
  const sessionIdActive=ref('')
  //对话历史集合
  const chatHistoryList=ref<PageResult<ChatHistory>>()

  //赋值选中的会话id
  const setSessionIdActive=(val:string)=>{
    sessionIdActive.value=val
  }

  //赋值问题
  function setQuestion(val:Question){
    question.value=val
  }
  //清除问题
  function clearQuestion(){
    question.value={prompt:''}
  }
  //获取并清除问题
  function getAndRemoveQuestion(){
    const val=question.value
    clearQuestion()
    return val
  }
  //赋值对话历史
  const setChatHistoryList=(val:PageResult<ChatHistory>)=>{
    chatHistoryList.value=val
  }
  //添加历史对话
  const pushChatHistoryList=(val:PageResult<ChatHistory>)=>{
    chatHistoryList.value!.data.push(...val.data)
    chatHistoryList.value!.total=val.total
  }
  return {
    setQuestion,getAndRemoveQuestion,
    chatHistoryList,setChatHistoryList,pushChatHistoryList,sessionIdActive,setSessionIdActive
  }
})