import axios from 'axios';
import { ApiResponse, MockProject, ProjectSummary, CreateProjectRequest, UpdateProjectRequest } from '../types';

const API_BASE = '/api';

export async function createProject(request: CreateProjectRequest): Promise<ApiResponse<MockProject>> {
  const response = await axios.post<ApiResponse<MockProject>>(`${API_BASE}/projects`, request);
  return response.data;
}

export async function getAllProjects(): Promise<ApiResponse<ProjectSummary[]>> {
  const response = await axios.get<ApiResponse<ProjectSummary[]>>(`${API_BASE}/projects`);
  return response.data;
}

export async function getProject(projectId: string): Promise<ApiResponse<MockProject>> {
  const response = await axios.get<ApiResponse<MockProject>>(`${API_BASE}/projects/${projectId}`);
  return response.data;
}

export async function updateProject(projectId: string, request: UpdateProjectRequest): Promise<ApiResponse<MockProject>> {
  const response = await axios.put<ApiResponse<MockProject>>(`${API_BASE}/projects/${projectId}`, request);
  return response.data;
}

export async function deleteProject(projectId: string): Promise<ApiResponse<void>> {
  const response = await axios.delete<ApiResponse<void>>(`${API_BASE}/projects/${projectId}`);
  return response.data;
}

export async function duplicateProject(projectId: string): Promise<ApiResponse<MockProject>> {
  const response = await axios.post<ApiResponse<MockProject>>(`${API_BASE}/projects/${projectId}/duplicate`);
  return response.data;
}
