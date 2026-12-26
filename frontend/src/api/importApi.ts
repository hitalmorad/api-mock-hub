import axios from 'axios';
import { ApiResponse, OpenApiImportResult } from '../types';

const API_BASE = '/api';

export async function importOpenApiFile(file: File): Promise<ApiResponse<OpenApiImportResult>> {
  const formData = new FormData();
  formData.append('file', file);

  const response = await axios.post<ApiResponse<OpenApiImportResult>>(
    `${API_BASE}/projects/import`,
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    }
  );

  return response.data;
}
