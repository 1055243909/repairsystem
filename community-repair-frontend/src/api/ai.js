import request from '../utils/request'

export const aiAPI = {
  chat(payload) {
    return request.post('/ai/chat', payload)
  },

  async chatStream(payload, onChunk) {
    const response = await fetch('http://localhost:8080/api/ai/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(payload)
    })

    if (!response.ok) {
      const text = await response.text()
      throw new Error(text || 'AI 流式请求失败')
    }

    if (!response.body) {
      const text = await response.text()
      onChunk(text)
      return text
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let fullText = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value, { stream: true })
      if (chunk) {
        fullText += chunk
        onChunk(chunk)
      }
    }

    const tail = decoder.decode()
    if (tail) {
      fullText += tail
      onChunk(tail)
    }

    return fullText
  }
}


