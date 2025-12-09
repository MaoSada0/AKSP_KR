import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const bucketApi = {
  createBucket: async (request) => {
    const response = await api.post('/buckets', request);
    return response.data;
  },

  getAllBuckets: async () => {
    const response = await api.get('/buckets');
    return response.data;
  },

  getBucketById: async (id) => {
    const response = await api.get(`/buckets/${id}`);
    return response.data;
  },

  getBucketByShareLink: async (shareLink) => {
    const response = await api.get(`/buckets/share/${shareLink}`);
    return response.data;
  },

  uploadFile: async (bucketId, file, uploadedBy) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('uploadedBy', uploadedBy);

    const response = await api.post(`/buckets/${bucketId}/files`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getFilesInBucket: async (bucketId) => {
    const response = await api.get(`/buckets/${bucketId}/files`);
    return response.data;
  },

  getFileDownloadUrl: async (fileId) => {
    const response = await api.get(`/files/${fileId}/download-url`);
    return response.data.downloadUrl;
  },

  deleteFile: async (fileId) => {
    const response = await api.delete(`/files/${fileId}`);
    return response.data;
  },
};

