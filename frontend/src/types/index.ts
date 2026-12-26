export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface EndpointInfo {
  path: string;
  method: string;
  operationId: string | null;
  summary: string | null;
  pathParameters: string[];
  queryParameters: string[];
}

export interface OpenApiImportResult {
  apiTitle: string;
  apiVersion: string;
  openApiVersion: string;
  totalEndpoints: number;
  methodCounts: Record<string, number>;
  endpoints: EndpointInfo[];
  availableLookupFields: string[];
  suggestedLookupField: string | null;
  suggestedResponseSource: string | null;
}

export type ProjectStatus = 'STOPPED' | 'RUNNING';
export type ResponseSource = 'EXCEL' | 'CSV' | 'JSON';

export interface MockProject {
  projectId: string;
  projectKey: string;
  projectName: string;
  description: string | null;
  lookupField: string;
  responseSource: ResponseSource;
  openApiFilePath: string;
  apiTitle: string;
  apiVersion: string;
  openApiVersion: string;
  totalEndpoints: number;
  selectedEndpoints: string[];
  status: ProjectStatus;
  createdDate: string;
  lastUpdatedDate: string;
}

export interface ProjectSummary {
  projectId: string;
  projectName: string;
  responseSource: ResponseSource;
  status: ProjectStatus;
  totalEndpoints: number;
  createdDate: string;
}

export interface CreateProjectRequest {
  projectName: string;
  description?: string;
  lookupField: string;
  responseSource: ResponseSource;
  selectedEndpoints: string[];
  openApiContent: string;
  apiTitle?: string;
  apiVersion?: string;
  openApiVersion?: string;
  totalEndpoints?: number;
}

export interface UpdateProjectRequest {
  projectName?: string;
  description?: string;
  lookupField?: string;
  responseSource?: ResponseSource;
  selectedEndpoints?: string[];
}
