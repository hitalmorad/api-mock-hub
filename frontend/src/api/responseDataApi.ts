import axios from 'axios';
import { ApiResponse } from '../types';

const API_BASE = '/api';

export async function uploadResponseData(projectId: string, files: File[]): Promise<ApiResponse<string[]>> {
  const formData = new FormData();
  files.forEach((file) => formData.append('files', file));

  const response = await axios.post<ApiResponse<string[]>>(
    `${API_BASE}/projects/${projectId}/response-data`,
    formData,
    { headers: { 'Content-Type': 'multipart/form-data' } }
  );
  return response.data;
}

export async function listResponseFiles(projectId: string): Promise<ApiResponse<string[]>> {
  const response = await axios.get<ApiResponse<string[]>>(
    `${API_BASE}/projects/${projectId}/response-data`
  );
  return response.data;
}

export async function deleteResponseFile(projectId: string, filename: string): Promise<ApiResponse<void>> {
  const response = await axios.delete<ApiResponse<void>>(
    `${API_BASE}/projects/${projectId}/response-data/${encodeURIComponent(filename)}`
  );
  return response.data;
}
