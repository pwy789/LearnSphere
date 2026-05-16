import type { Category } from "@/types/Category";
import { defineStore } from "pinia";
import { ref } from "vue";

export const useCategoryStore= defineStore('courseCategory',()=>{
   const category=ref<Category[]>([])

   function setCategory(val:Category[]){
    category.value=val
   }
  return {category,setCategory}
},{
  persist:true
})