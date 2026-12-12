import axios from 'axios';

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api'
});

const unwrap = (response) => response.data?.data ?? response.data;

const notificationApi = {
  async list() {
    const response = await client.get('/admin/notifications');
    return unwrap(response);
  },
  async create(notification) {
    const response = await client.post('/admin/notifications', notification);
    return unwrap(response);
  }
};

export default notificationApi;
