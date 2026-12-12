import axios from 'axios';

const faqApiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api'
});

// GET /admin/faqs returns { categories, faqs }; askQuestion posts to /admin/faqs/questions.
const unwrap = (response) => response.data?.data ?? response.data;

const faqApi = {
  async list() {
    const response = await faqApiClient.get('/admin/faqs');
    return unwrap(response);
  },
  async create(faq) {
    const response = await faqApiClient.post('/admin/faqs', faq);
    return unwrap(response);
  },
  async update(id, faq) {
    const response = await faqApiClient.put(`/admin/faqs/${encodeURIComponent(id)}`, faq);
    return unwrap(response);
  },
  async remove(id) {
    await faqApiClient.delete(`/admin/faqs/${encodeURIComponent(id)}`);
  },
  async createCategory(category) {
    const response = await faqApiClient.post('/admin/faqs/categories', category);
    return unwrap(response);
  },
  async askQuestion(request) {
    const response = await faqApiClient.post('/admin/faqs/questions', request);
    return unwrap(response);
  }
};

export default faqApi;
