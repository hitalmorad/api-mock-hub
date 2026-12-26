import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Typography,
  Stepper,
  Step,
  StepLabel,
  Button,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Checkbox,
  Alert,
  CircularProgress,
  Paper,
  Chip,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Divider,
} from '@mui/material';
import FileUpload from '../components/FileUpload';
import { importOpenApiFile } from '../api/importApi';
import { createProject } from '../api/projectApi';
import { OpenApiImportResult, ResponseSource } from '../types';

const steps = ['Upload OpenAPI', 'Configure', 'Review & Deploy'];

const METHOD_COLORS: Record<string, 'success' | 'primary' | 'warning' | 'error' | 'info'> = {
  GET: 'success',
  POST: 'primary',
  PUT: 'warning',
  DELETE: 'error',
  PATCH: 'info',
};

const RESPONSE_SOURCE_OPTIONS: { value: ResponseSource; label: string }[] = [
  { value: 'EXCEL', label: 'Excel (.xlsx)' },
  { value: 'CSV', label: 'CSV' },
  { value: 'JSON', label: 'JSON Repository' },
];

function CreateProjectPage() {
  const navigate = useNavigate();
  const [activeStep, setActiveStep] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Step 1: Import result
  const [importResult, setImportResult] = useState<OpenApiImportResult | null>(null);
  const [openApiContent, setOpenApiContent] = useState<string>('');

  // Step 2: Configuration
  const [projectName, setProjectName] = useState('');
  const [description, setDescription] = useState('');
  const [responseSource, setResponseSource] = useState<ResponseSource>('EXCEL');
  const [lookupField, setLookupField] = useState('');
  const [selectedEndpoints, setSelectedEndpoints] = useState<string[]>([]);

  const handleFileSelected = async (file: File) => {
    setLoading(true);
    setError(null);

    const reader = new FileReader();
    reader.onload = (e) => {
      setOpenApiContent(e.target?.result as string || '');
    };
    reader.readAsText(file);

    try {
      const response = await importOpenApiFile(file);
      if (response.success) {
        const result = response.data;
        setImportResult(result);

        setProjectName(result.apiTitle || '');
        setResponseSource('EXCEL');
        setLookupField(result.suggestedLookupField || '');
        setSelectedEndpoints(
          result.endpoints.map((ep) => `${ep.method} ${ep.path}`)
        );

        setActiveStep(1);
      } else {
        setError(response.message);
      }
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axiosErr = err as { response?: { data?: { message?: string } } };
        setError(axiosErr.response?.data?.message || 'Failed to parse the OpenAPI file.');
      } else {
        setError('Failed to connect to the server.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleEndpointToggle = (endpoint: string) => {
    setSelectedEndpoints((prev) =>
      prev.includes(endpoint)
        ? prev.filter((e) => e !== endpoint)
        : [...prev, endpoint]
    );
  };

  const handleSelectAll = () => {
    if (!importResult) return;
    const all = importResult.endpoints.map((ep) => `${ep.method} ${ep.path}`);
    setSelectedEndpoints(all);
  };

  const handleDeselectAll = () => {
    setSelectedEndpoints([]);
  };

  const handleNext = () => {
    if (activeStep === 1) {
      if (!projectName.trim()) {
        setError('Project name is required.');
        return;
      }
      if (!lookupField) {
        setError('Lookup field is required.');
        return;
      }
      if (!responseSource) {
        setError('Response source is required.');
        return;
      }
      if (selectedEndpoints.length === 0) {
        setError('At least one endpoint must be selected.');
        return;
      }
      setError(null);
    }
    setActiveStep((prev) => prev + 1);
  };

  const handleBack = () => {
    setError(null);
    setActiveStep((prev) => prev - 1);
  };

  const handleCreateProject = async () => {
    setLoading(true);
    setError(null);

    try {
      const response = await createProject({
        projectName: projectName.trim(),
        description: description.trim() || undefined,
        lookupField,
        responseSource,
        selectedEndpoints,
        openApiContent,
        apiTitle: importResult?.apiTitle,
        apiVersion: importResult?.apiVersion,
        openApiVersion: importResult?.openApiVersion,
        totalEndpoints: selectedEndpoints.length,
      });

      if (response.success) {
        navigate(`/projects/${response.data.projectId}`);
      } else {
        setError(response.message);
      }
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axiosErr = err as { response?: { data?: { message?: string } } };
        setError(axiosErr.response?.data?.message || 'Failed to create project.');
      } else {
        setError('Failed to connect to the server.');
      }
    } finally {
      setLoading(false);
    }
  };

  const getResponseSourceLabel = (value: ResponseSource): string => {
    return RESPONSE_SOURCE_OPTIONS.find((o) => o.value === value)?.label || value;
  };

  return (
    <Box sx={{ p: 4, maxWidth: 900, mx: 'auto' }}>
      <Typography variant="h4" gutterBottom>
        Create Mock API
      </Typography>

      <Stepper activeStep={activeStep} sx={{ mb: 4 }}>
        {steps.map((label) => (
          <Step key={label}>
            <StepLabel>{label}</StepLabel>
          </Step>
        ))}
      </Stepper>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {/* Step 1: Upload */}
      {activeStep === 0 && (
        <Box>
          <Typography variant="body1" color="text.secondary" sx={{ mb: 3 }}>
            Upload your OpenAPI specification to get started.
          </Typography>
          <FileUpload
            onFileSelected={handleFileSelected}
            accept=".yaml,.yml,.json"
            disabled={loading}
          />
          {loading && (
            <Box sx={{ display: 'flex', justifyContent: 'center', mt: 3 }}>
              <CircularProgress size={24} />
              <Typography sx={{ ml: 1 }}>Parsing specification...</Typography>
            </Box>
          )}
        </Box>
      )}

      {/* Step 2: Configure */}
      {activeStep === 1 && importResult && (
        <Box>
          <Paper variant="outlined" sx={{ p: 3, mb: 3 }}>
            <Typography variant="subtitle2" color="text.secondary" gutterBottom>
              Detected from OpenAPI
            </Typography>
            <Typography variant="body2">
              {importResult.apiTitle} (v{importResult.apiVersion}) • OpenAPI {importResult.openApiVersion} • {importResult.totalEndpoints} endpoints
            </Typography>
          </Paper>

          <TextField
            fullWidth
            label="Project Name"
            value={projectName}
            onChange={(e) => setProjectName(e.target.value)}
            sx={{ mb: 2 }}
            required
          />

          <TextField
            fullWidth
            label="Description (optional)"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            sx={{ mb: 2 }}
            multiline
            rows={2}
          />

          <FormControl fullWidth sx={{ mb: 2 }}>
            <InputLabel>Response Source</InputLabel>
            <Select
              value={responseSource}
              label="Response Source"
              onChange={(e) => setResponseSource(e.target.value as ResponseSource)}
            >
              {RESPONSE_SOURCE_OPTIONS.map((opt) => (
                <MenuItem key={opt.value} value={opt.value}>
                  {opt.label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <FormControl fullWidth sx={{ mb: 3 }}>
            <InputLabel>Lookup Field</InputLabel>
            <Select
              value={lookupField}
              label="Lookup Field"
              onChange={(e) => setLookupField(e.target.value)}
            >
              {importResult.availableLookupFields.map((field) => (
                <MenuItem key={field} value={field}>
                  {field}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <Divider sx={{ mb: 2 }} />

          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1 }}>
            <Typography variant="subtitle1">
              Endpoints ({selectedEndpoints.length} selected)
            </Typography>
            <Box>
              <Button size="small" onClick={handleSelectAll}>Select All</Button>
              <Button size="small" onClick={handleDeselectAll}>Deselect All</Button>
            </Box>
          </Box>

          <TableContainer component={Paper} variant="outlined" sx={{ maxHeight: 300 }}>
            <Table size="small" stickyHeader>
              <TableHead>
                <TableRow>
                  <TableCell padding="checkbox"></TableCell>
                  <TableCell>Method</TableCell>
                  <TableCell>Path</TableCell>
                  <TableCell>Summary</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {importResult.endpoints.map((ep, idx) => {
                  const key = `${ep.method} ${ep.path}`;
                  return (
                    <TableRow key={idx}>
                      <TableCell padding="checkbox">
                        <Checkbox
                          checked={selectedEndpoints.includes(key)}
                          onChange={() => handleEndpointToggle(key)}
                          size="small"
                        />
                      </TableCell>
                      <TableCell>
                        <Chip
                          label={ep.method}
                          size="small"
                          color={METHOD_COLORS[ep.method] || 'default'}
                        />
                      </TableCell>
                      <TableCell><code>{ep.path}</code></TableCell>
                      <TableCell>{ep.summary || '—'}</TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          </TableContainer>

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 3 }}>
            <Button onClick={handleBack}>Back</Button>
            <Button variant="contained" onClick={handleNext}>
              Next
            </Button>
          </Box>
        </Box>
      )}

      {/* Step 3: Review & Create */}
      {activeStep === 2 && importResult && (
        <Box>
          <Paper variant="outlined" sx={{ p: 3 }}>
            <Typography variant="h6" gutterBottom>Project Summary</Typography>

            <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2 }}>
              <Box>
                <Typography variant="caption" color="text.secondary">Project Name</Typography>
                <Typography variant="body1">{projectName}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Response Source</Typography>
                <Typography variant="body1">{getResponseSourceLabel(responseSource)}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Lookup Field</Typography>
                <Typography variant="body1">{lookupField}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">Selected Endpoints</Typography>
                <Typography variant="body1">{selectedEndpoints.length}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">API Title</Typography>
                <Typography variant="body1">{importResult.apiTitle}</Typography>
              </Box>
              <Box>
                <Typography variant="caption" color="text.secondary">OpenAPI Version</Typography>
                <Typography variant="body1">{importResult.openApiVersion}</Typography>
              </Box>
            </Box>

            {description && (
              <Box sx={{ mt: 2 }}>
                <Typography variant="caption" color="text.secondary">Description</Typography>
                <Typography variant="body1">{description}</Typography>
              </Box>
            )}
          </Paper>

          <Box sx={{ display: 'flex', justifyContent: 'space-between', mt: 3 }}>
            <Button onClick={handleBack}>Back</Button>
            <Button
              variant="contained"
              color="primary"
              onClick={handleCreateProject}
              disabled={loading}
            >
              {loading ? <CircularProgress size={20} /> : 'Create Project'}
            </Button>
          </Box>
        </Box>
      )}
    </Box>
  );
}

export default CreateProjectPage;
