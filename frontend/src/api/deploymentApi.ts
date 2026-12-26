import axios from 'axios';
import { ApiResponse } from '../types';

const API_BASE = '/api';

export interface DeploymentResponse {
  projectId: string;
  projectName: string;
  status: string;
  mockUrl: string | null;
}

export async function deployProject(projectId: string): Promise<ApiResponse<DeploymentResponse>> {
  const response = await axios.post<ApiResponse<DeploymentResponse>>(
    `${API_BASE}/projects/${projectId}/deploy`
  );
  return response.data;
}

export async function startProject(projectId: string): Promise<ApiResponse<DeploymentResponse>> {
  const response = await axios.post<ApiResponse<DeploymentResponse>>(
    `${API_BASE}/projects/${projectId}/start`
  );
  return response.data;
}

export async function stopProject(projectId: string): Promise<ApiResponse<DeploymentResponse>> {
  const response = await axios.post<ApiResponse<DeploymentResponse>>(
    `${API_BASE}/projects/${projectId}/stop`
  );
  return response.data;
}
