import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useVolunteerStore = defineStore('volunteer', () => {
  const inputData = ref({})
  const plans = ref([])

  function setInputData(d) { inputData.value = d }
  function savePlan(p) {
    p.id = Date.now()
    p.createdAt = new Date().toISOString()
    plans.value.push(p)
    return true
  }

  return { inputData, plans, setInputData, savePlan }
})
