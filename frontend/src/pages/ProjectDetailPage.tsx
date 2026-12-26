import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Box,
  Typography,
  Button,
  Paper,
  Chip,
  Divider,
  Alert,
  CircularProgress,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import ContentCopyIcon from '@mui/icons-material/ContentCopy';
import SaveIcon from '@mui/icons-material/Save';
import CancelIcon from '@mui/icons-material/Cancel';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import StopIcon from '@mui/icons-material/Stop';
import { getProject, updateProject, deleteProject, duplicateProject } from '../api/projectApi';
import { startProject as startProjectApi, stopProject as stopProjectApi } from '../api/deploymentApi';
import { MockProject, UpdateProjectRequest, ResponseSource } from '../types';
import ResponseDataPanel from '../components/ResponseDataPanel';

const RESPONSE_SOURCE_OPTIONS: { value: ResponseSource; label: string }[] = [
  { value: 'EXCEL', label: 'Excel (.xlsx)' },
  { value: 'CSV', label: 'CSV' },
  { value: 'JSON', label: 'JSON Repository' },
];

const RESPONSE_SOURCE_LABELS: Record<string, string> = {
  EXCEL: 'Excel',
  CSV: 'CSV',
  JSON: 'JSON Repository',
};

function ProjectDetailPage() {
  const { projectId } = useParams<{ projectId: string }>();
  const navigate = useNavigate();
  const [project, setProject] = useState<MockProject | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editing, setEditing] = useState(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [mockUrl, setMockUrl] = useState<string | null>(null);

  // Edit form state
  const [editName, setEditName] = useState('');
  const [editDescription, setEditDescription] = useState('');
  const [editLookupField, setEditLookupField] = useState('');
  const [editResponseSource, setEditResponseSource] = useState<ResponseSource>('EXCEL');

  const loadProject = async () => {
    if (!projectId) return;
    setLoading(true);
    try {
      const response = await getProject(projectId);
      if (response.success) {
        setProject(response.data);
        setEditName(response.data.projectName);
        setEditDescription(response.data.description || '');
        setEditLookupField(response.data.lookupField);
        setEditResponseSource(response.data.responseSource);
      } else {
        setError(response.message);
      }
    } catch {
      setError('Failed to load project.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProject();
  }, [projectId]);

  const handleSave = async () => {
    if (!projectId) return;
    setError(null);

    const request: UpdateProjectRequest = {};
    if (editName !== project?.projectName) request.projectName = editName;
    if (editDescription !== (project?.description || '')) request.description = editDescription;
    if (editLookupField !== project?.lookupField) request.lookupField = editLookupField;
    if (editResponseSource !== project?.responseSource) request.responseSource = editResponseSource;

    try {
      const response = await updateProject(projectId, request);
      if (response.success) {
        setProject(response.data);
        setEditing(false);
      } else {
        setError(response.message);
      }
    } catch {
      setError('Failed to update project.');
    }
  };

  const handleDelete = async () => {
    if (!projectId) return;
    try {
      await deleteProject(projectId);
      navigate('/projects');
    } catch {
      setError('Failed to delete project.');
    }
  };

  const handleDuplicate = async () => {
    if (!projectId) return;
    try {
      const response = await duplicateProject(projectId);
      if (response.success) {
        navigate(`/projects/${response.data.projectId}`);
      }
    } catch {
      setError('Failed to duplicate project.');
    }
  };

  const handleStart = async () => {
    if (!projectId) return;
    setError(null);
    try {
      const response = await startProjectApi(projectId);
      if (response.success) {
        setMockUrl(response.data.mockUrl);
        loadProject();
      } else {
        setError(response.message);
      }
    } catch {
      setError('Failed to start project.');
    }
  };

  const handleStop = async () => {
    if (!projectId) return;
    setError(null);
    try {
      const response = await stopProjectApi(projectId);
      if (response.success) {
        setMockUrl(null);
        loadProject();
      } else {
        setError(response.message);
      }
    } catch {
      setError('Failed to stop project.');
    }
  };

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', mt: 8 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!project) {
    return (
      <Box sx={{ p: 4 }}>
        <Alert severity="error">Project not found.</Alert>
        <Button startIcon={<ArrowBackIcon />} onClick={() => navigate('/projects')} sx={{ mt: 2 }}>
          Back to Projects
        </Button>
      </Box>
    );
  }

  return (
    <Box sx={{ p: 4, maxWidth: 800, mx: 'auto' }}>
      <Button
        startIcon={<ArrowBackIcon />}
        onClick={() => navigate('/projects')}
        sx={{ mb: 2 }}
      >
        Back to Projects
      </Button>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      <Paper variant="outlined" sx={{ p: 3 }}>
        {/* Header */}
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
          {editing ? (
            <TextField
              value={editName}
              onChange={(e) => setEditName(e.target.value)}
              variant="standard"
              sx={{ fontSize: '1.5rem' }}
              fullWidth
            />
          ) : (
            <Typography variant="h5">{project.projectName}</Typography>
          )}
          <Chip
            label={project.status === 'RUNNING' ? 'Running' : 'Stopped'}
            color={project.status === 'RUNNING' ? 'success' : 'default'}
            size="small"
          />
        </Box>

        <Divider sx={{ mb: 2 }} />

        {/* Project Info */}
        {editing ? (
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            <TextField
              label="Description"
              value={editDescription}
              onChange={(e) => setEditDescription(e.target.value)}
              multiline
              rows={2}
              fullWidth
            />
            <FormControl fullWidth>
              <InputLabel>Response Source</InputLabel>
              <Select
                value={editResponseSource}
                label="Response Source"
                onChange={(e) => setEditResponseSource(e.target.value as ResponseSource)}
              >
                {RESPONSE_SOURCE_OPTIONS.map((opt) => (
                  <MenuItem key={opt.value} value={opt.value}>
                    {opt.label}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
            <TextField
              label="Lookup Field"
              value={editLookupField}
              onChange={(e) => setEditLookupField(e.target.value)}
              fullWidth
            />
          </Box>
        ) : (
          <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2 }}>
            <Box>
              <Typography variant="caption" color="text.secondary">API Title</Typography>
              <Typography variant="body1">{project.apiTitle}</Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">API Version</Typography>
              <Typography variant="body1">{project.apiVersion}</Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">OpenAPI Version</Typography>
              <Typography variant="body1">{project.openApiVersion}</Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">Response Source</Typography>
              <Typography variant="body1">
                {RESPONSE_SOURCE_LABELS[project.responseSource] || project.responseSource}
              </Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">Lookup Field</Typography>
              <Typography variant="body1">{project.lookupField}</Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">Total Endpoints</Typography>
              <Typography variant="body1">{project.totalEndpoints}</Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">Created</Typography>
              <Typography variant="body1">
                {new Date(project.createdDate).toLocaleString()}
              </Typography>
            </Box>
            <Box>
              <Typography variant="caption" color="text.secondary">Last Updated</Typography>
              <Typography variant="body1">
                {new Date(project.lastUpdatedDate).toLocaleString()}
              </Typography>
            </Box>
            {project.description && (
              <Box sx={{ gridColumn: '1 / -1' }}>
                <Typography variant="caption" color="text.secondary">Description</Typography>
                <Typography variant="body1">{project.description}</Typography>
              </Box>
            )}
          </Box>
        )}

        <Divider sx={{ my: 2 }} />

        {/* Actions */}
        <Box sx={{ display: 'flex', gap: 1, flexWrap: 'wrap' }}>
          {editing ? (
            <>
              <Button
                variant="contained"
                startIcon={<SaveIcon />}
                onClick={handleSave}
              >
                Save
              </Button>
              <Button
                startIcon={<CancelIcon />}
                onClick={() => setEditing(false)}
              >
                Cancel
              </Button>
            </>
          ) : (
            <>
              {project.status === 'RUNNING' ? (
                <Button
                  variant="contained"
                  color="error"
                  startIcon={<StopIcon />}
                  onClick={handleStop}
                >
                  Stop
                </Button>
              ) : (
                <Button
                  variant="contained"
                  color="success"
                  startIcon={<PlayArrowIcon />}
                  onClick={handleStart}
                >
                  Start
                </Button>
              )}
              <Button
                variant="outlined"
                startIcon={<EditIcon />}
                onClick={() => setEditing(true)}
              >
                Edit
              </Button>
              <Button
                variant="outlined"
                startIcon={<ContentCopyIcon />}
                onClick={handleDuplicate}
              >
                Duplicate
              </Button>
              <Button
                variant="outlined"
                color="error"
                startIcon={<DeleteIcon />}
                onClick={() => setDeleteDialogOpen(true)}
              >
                Delete
              </Button>
            </>
          )}
        </Box>
      </Paper>

      {/* Mock URL */}
      {project.status === 'RUNNING' && (
        <Paper variant="outlined" sx={{ p: 2, mt: 2, backgroundColor: 'success.50' }}>
          <Typography variant="subtitle2" color="text.secondary">Mock API URL</Typography>
          <Typography variant="body1" sx={{ fontFamily: 'monospace', mt: 0.5 }}>
            http://localhost:8080{mockUrl || `/mock/${project.projectKey}`}
          </Typography>
        </Paper>
      )}

      {/* Selected Endpoints */}
      {!editing && project.selectedEndpoints && project.selectedEndpoints.length > 0 && (
        <Paper variant="outlined" sx={{ p: 3, mt: 3 }}>
          <Typography variant="h6" gutterBottom>Selected Endpoints</Typography>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 0.5 }}>
            {project.selectedEndpoints.map((ep, idx) => (
              <Typography key={idx} variant="body2" sx={{ fontFamily: 'monospace' }}>
                {ep}
              </Typography>
            ))}
          </Box>
        </Paper>
      )}

      {/* Response Data */}
      {!editing && (
        <Box sx={{ mt: 3 }}>
          <ResponseDataPanel projectId={project.projectId} responseSource={project.responseSource} />
        </Box>
      )}

      {/* Delete Dialog */}
      <Dialog open={deleteDialogOpen} onClose={() => setDeleteDialogOpen(false)}>
        <DialogTitle>Delete Project</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Are you sure you want to delete &quot;{project.projectName}&quot;? This will remove all project files and cannot be undone.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleDelete} color="error" variant="contained">Delete</Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}

export default ProjectDetailPage;
