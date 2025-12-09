import axios from 'axios';
import { Bucket, CreateBucketRequest, FileMetadata } from './types';

// Используем относительный URL - Traefik будет маршрутизировать запросы к backend
const API_BASE_URL = process.env.REACT_APP_API_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const bucketApi = {
  createBucket: async (request: CreateBucketRequest): Promise<Bucket> => {
    const response = await api.post('/buckets', request);
    return response.data;
  },

  getAllBuckets: async (): Promise<Bucket[]> => {
    const response = await api.get('/buckets');
    return response.data;
  },

  getBucketById: async (id: string): Promise<Bucket> => {
    const response = await api.get(`/buckets/${id}`);
    return response.data;
  },

  getBucketByShareLink: async (shareLink: string): Promise<Bucket> => {
    const response = await api.get(`/buckets/share/${shareLink}`);
    return response.data;
  },

  uploadFile: async (
    bucketId: string,
    file: File,
    uploadedBy: string
  ): Promise<FileMetadata> => {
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

  getFilesInBucket: async (bucketId: string): Promise<FileMetadata[]> => {
    const response = await api.get(`/buckets/${bucketId}/files`);
    return response.data;
  },

  getFileDownloadUrl: async (fileId: string): Promise<string> => {
    const response = await api.get(`/files/${fileId}/download-url`);
    return response.data.downloadUrl;
  },

  deleteFile: async (fileId: string): Promise<void> => {
    await api.delete(`/files/${fileId}`);
  },
};

