import { useEffect, useState, useCallback } from 'react';
import {
  Box,
  Typography,
  Button,
  Paper,
  List,
  ListItem,
  ListItemText,
  ListItemSecondaryAction,
  IconButton,
  Alert,
  CircularProgress,
  Chip,
  TextField,
  Divider,
} from '@mui/material';
import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import DeleteIcon from '@mui/icons-material/Delete';
import InsertDriveFileIcon from '@mui/icons-material/InsertDriveFile';
import AutoFixHighIcon from '@mui/icons-material/AutoFixHigh';
import axios from 'axios';
import { uploadResponseData, listResponseFiles, deleteResponseFile } from '../api/responseDataApi';
import { ApiResponse, ResponseSource } from '../types';

interface ResponseDataPanelProps {
  projectId: string;
  responseSource: ResponseSource;
}

const ACCEPTED_FILES: Record<ResponseSource, string> = {
  EXCEL: '.xlsx',
  CSV: '.csv',
  JSON: '.json',
};

const SOURCE_LABELS: Record<ResponseSource, string> = {
  EXCEL: 'Excel (.xlsx)',
  CSV: 'CSV (.csv)',
  JSON: 'JSON (.json)',
};

function ResponseDataPanel({ projectId, responseSource }: ResponseDataPanelProps) {
  const [files, setFiles] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [numberOfRecords, setNumberOfRecords] = useState(10);

  const loadFiles = useCallback(async () => {
    setLoading(true);
    try {
      const response = await listResponseFiles(projectId);
      if (response.success) {
        setFiles(response.data);
      }
    } catch {
      setError('Failed to load response files.');
    } finally {
      setLoading(false);
    }
  }, [projectId]);

  useEffect(() => {
    loadFiles();
  }, [loadFiles]);

  const handleUpload = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFiles = event.target.files;
    if (!selectedFiles || selectedFiles.length === 0) return;

    setUploading(true);
    setError(null);
    setSuccessMessage(null);

    try {
      const fileArray = Array.from(selectedFiles);
      const response = await uploadResponseData(projectId, fileArray);
      if (response.success) {
        setSuccessMessage(`Uploaded ${response.data.length} file(s) successfully.`);
        loadFiles();
      } else {
        setError(response.message);
      }
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axiosErr = err as { response?: { data?: { message?: string } } };
        setError(axiosErr.response?.data?.message || 'Upload failed.');
      } else {
        setError('Failed to upload files.');
      }
    } finally {
      setUploading(false);
      event.target.value = '';
    }
  };

  const handleDelete = async (filename: string) => {
    setError(null);
    setSuccessMessage(null);
    try {
      await deleteResponseFile(projectId, filename);
      setSuccessMessage(`Deleted: ${filename}`);
      loadFiles();
    } catch {
      setError(`Failed to delete: ${filename}`);
    }
  };

  const handleGenerateTestData = async () => {
    if (numberOfRecords < 1 || numberOfRecords > 1000) {
      setError('Number of records must be between 1 and 1000.');
      return;
    }

    setGenerating(true);
    setError(null);
    setSuccessMessage(null);

    try {
      const response = await axios.post<ApiResponse<{ generatedRecords: number; filesCreated: number; responseSource: string; outputFolder: string }>>(
        `/api/projects/${projectId}/generate-test-data?numberOfRecords=${numberOfRecords}`
      );
      if (response.data.success) {
        const summary = response.data.data;
        setSuccessMessage(
          `Generated ${summary.generatedRecords} records (${summary.filesCreated} file${summary.filesCreated > 1 ? 's' : ''}) into ${summary.outputFolder}`
        );
        loadFiles();
      } else {
        setError(response.data.message);
      }
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'response' in err) {
        const axiosErr = err as { response?: { data?: { message?: string } } };
        setError(axiosErr.response?.data?.message || 'Generation failed.');
      } else {
        setError('Failed to generate test data.');
      }
    } finally {
      setGenerating(false);
    }
  };

  return (
    <Paper variant="outlined" sx={{ p: 3 }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
        <Typography variant="h6">Response Data</Typography>
        <Chip label={SOURCE_LABELS[responseSource]} size="small" variant="outlined" />
      </Box>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      {successMessage && (
        <Alert severity="success" sx={{ mb: 2 }} onClose={() => setSuccessMessage(null)}>
          {successMessage}
        </Alert>
      )}

      {/* Upload */}
      <Box sx={{ display: 'flex', gap: 1, mb: 2 }}>
        <Button
          variant="contained"
          component="label"
          startIcon={uploading ? <CircularProgress size={16} /> : <CloudUploadIcon />}
          disabled={uploading}
        >
          Upload Files
          <input
            type="file"
            hidden
            multiple
            accept={ACCEPTED_FILES[responseSource]}
            onChange={handleUpload}
          />
        </Button>
      </Box>

      <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
        Accepted format: {SOURCE_LABELS[responseSource]}
      </Typography>

      <Divider sx={{ my: 2 }} />

      {/* Generate Sample Data */}
      <Typography variant="subtitle2" sx={{ mb: 1 }}>
        Generate Sample Data
      </Typography>
      <Box sx={{ display: 'flex', gap: 1, alignItems: 'center', mb: 2 }}>
        <TextField
          label="Records"
          type="number"
          value={numberOfRecords}
          onChange={(e) => setNumberOfRecords(parseInt(e.target.value) || 0)}
          inputProps={{ min: 1, max: 1000 }}
          size="small"
          sx={{ width: 120 }}
        />
        <Button
          variant="outlined"
          startIcon={generating ? <CircularProgress size={16} /> : <AutoFixHighIcon />}
          onClick={handleGenerateTestData}
          disabled={generating}
        >
          {generating ? 'Generating...' : 'Generate'}
        </Button>
      </Box>

      <Divider sx={{ my: 2 }} />

      {/* File List */}
      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 2 }}>
          <CircularProgress size={24} />
        </Box>
      ) : files.length === 0 ? (
        <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center', py: 2 }}>
          No response files yet. Upload your own or generate sample data.
        </Typography>
      ) : (
        <List dense>
          {files.map((filename) => (
            <ListItem key={filename} divider>
              <InsertDriveFileIcon sx={{ mr: 1, color: 'action.active', fontSize: 20 }} />
              <ListItemText primary={filename} />
              <ListItemSecondaryAction>
                <IconButton
                  edge="end"
                  size="small"
                  title="Delete"
                  onClick={() => handleDelete(filename)}
                >
                  <DeleteIcon fontSize="small" />
                </IconButton>
              </ListItemSecondaryAction>
            </ListItem>
          ))}
        </List>
      )}
    </Paper>
  );
}

export default ResponseDataPanel;
