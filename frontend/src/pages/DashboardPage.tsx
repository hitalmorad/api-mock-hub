import { useNavigate } from 'react-router-dom';
import { Box, Typography, Card, CardContent, CardActionArea, Grid } from '@mui/material';
import AddCircleOutlineIcon from '@mui/icons-material/AddCircleOutline';
import FolderOpenIcon from '@mui/icons-material/FolderOpen';
import DataObjectIcon from '@mui/icons-material/DataObject';

function DashboardPage() {
  const navigate = useNavigate();

  const actions = [
    {
      title: 'Create Mock API',
      description: 'Upload OpenAPI and create a new Mock Project',
      icon: <AddCircleOutlineIcon sx={{ fontSize: 48, color: 'primary.main' }} />,
      path: '/create',
    },
    {
      title: 'My Projects',
      description: 'View and manage your Mock Projects',
      icon: <FolderOpenIcon sx={{ fontSize: 48, color: 'primary.main' }} />,
      path: '/projects',
    },
    {
      title: 'Generate Test Data',
      description: 'Open a project to generate sample test data',
      icon: <DataObjectIcon sx={{ fontSize: 48, color: 'primary.main' }} />,
      path: '/projects',
    },
  ];

  return (
    <Box sx={{ p: 4 }}>
      <Box sx={{ textAlign: 'center', mb: 6 }}>
        <Typography variant="h3" gutterBottom>
          API Mock Hub
        </Typography>
        <Typography variant="h6" color="text.secondary">
          Create, deploy and manage Mock REST APIs in minutes
        </Typography>
      </Box>

      <Grid container spacing={4} justifyContent="center" sx={{ maxWidth: 900, mx: 'auto' }}>
        {actions.map((action) => (
          <Grid item xs={12} sm={6} md={4} key={action.title}>
            <Card
              variant="outlined"
              sx={{
                height: '100%',
                transition: 'box-shadow 0.2s',
                '&:hover': { boxShadow: 4 },
              }}
            >
              <CardActionArea
                onClick={() => navigate(action.path)}
                sx={{ height: '100%', p: 3, textAlign: 'center' }}
              >
                <CardContent>
                  {action.icon}
                  <Typography variant="h6" sx={{ mt: 2, mb: 1 }}>
                    {action.title}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {action.description}
                  </Typography>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>

      <Box sx={{ textAlign: 'center', mt: 8 }}>
        <Typography variant="caption" color="text.secondary">
          Version 1.0.0
        </Typography>
      </Box>
    </Box>
  );
}

export default DashboardPage;
