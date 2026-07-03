import { Box, Typography, Card, CardContent, Grid, Avatar, Chip } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { authApi } from '../services/endpoints';
import { useAuth } from '../context/AuthContext';

export default function ProfilePage() {
  const { user } = useAuth();
  const { data: profile } = useQuery({
    queryKey: ['profile'],
    queryFn: () => authApi.getProfile().then((r) => r.data),
  });

  const displayName = profile
    ? `${profile.firstName} ${profile.lastName}`
    : user?.fullName || 'User';

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>My Profile</Typography>
      <Card sx={{ maxWidth: 600 }}>
        <CardContent>
          <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
            <Avatar sx={{ width: 80, height: 80, bgcolor: 'primary.main', fontSize: 32, mr: 3 }}>
              {displayName.charAt(0)}
            </Avatar>
            <Box>
              <Typography variant="h5" fontWeight={700}>{displayName}</Typography>
              <Chip label={profile?.role || user?.role} color="primary" size="small" sx={{ mt: 1 }} />
            </Box>
          </Box>
          <Grid container spacing={2}>
            <Grid item xs={6}><Typography color="text.secondary">Username</Typography><Typography fontWeight={600}>{profile?.username || user?.username}</Typography></Grid>
            <Grid item xs={6}><Typography color="text.secondary">Email</Typography><Typography fontWeight={600}>{profile?.email || user?.email}</Typography></Grid>
            <Grid item xs={6}><Typography color="text.secondary">Department</Typography><Typography fontWeight={600}>{profile?.department || '—'}</Typography></Grid>
            <Grid item xs={6}><Typography color="text.secondary">Specialty</Typography><Typography fontWeight={600}>{profile?.specialty || '—'}</Typography></Grid>
          </Grid>
        </CardContent>
      </Card>
    </Box>
  );
}
