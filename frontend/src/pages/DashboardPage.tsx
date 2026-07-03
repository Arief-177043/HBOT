import { Grid, Typography, Card, CardContent, Box, List, ListItem, ListItemText, LinearProgress } from '@mui/material';
import HotelIcon from '@mui/icons-material/Hotel';
import PersonIcon from '@mui/icons-material/Person';
import EventAvailableIcon from '@mui/icons-material/EventAvailable';
import CleaningServicesIcon from '@mui/icons-material/CleaningServices';
import BuildIcon from '@mui/icons-material/Build';
import QueueIcon from '@mui/icons-material/Queue';
import EmergencyIcon from '@mui/icons-material/Report';
import { useQuery } from '@tanstack/react-query';
import { Chart as ChartJS, ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement } from 'chart.js';
import { Doughnut, Bar } from 'react-chartjs-2';
import { motion } from 'framer-motion';
import StatCard from '../components/common/StatCard';
import { dashboardApi } from '../services/endpoints';

ChartJS.register(ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement);

export default function DashboardPage() {
  const { data: stats, isLoading } = useQuery({
    queryKey: ['dashboard'],
    queryFn: () => dashboardApi.getStats().then((r) => r.data),
    refetchInterval: 30000,
  });

  const statusData = stats ? {
    labels: Object.keys(stats.statusBreakdown),
    datasets: [{
      data: Object.values(stats.statusBreakdown),
      backgroundColor: ['#2E7D32', '#C62828', '#F57C00', '#1565C0', '#6A1B9A', '#00838F', '#4E342E', '#616161'],
    }],
  } : null;

  const wardData = stats ? {
    labels: Object.keys(stats.wardOccupancy),
    datasets: [{ label: 'Occupied Beds', data: Object.values(stats.wardOccupancy), backgroundColor: '#1565C0' }],
  } : null;

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>
        Real-Time Dashboard
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Live hospital bed intelligence and resource optimization
      </Typography>

      <Grid container spacing={3}>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Hospital Occupancy" value={`${stats?.hospitalOccupancy ?? 0}%`}
            icon={<HotelIcon />} color="#1565C0" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Free Beds" value={stats?.freeBeds ?? 0} subtitle={`of ${stats?.totalBeds ?? 0} total`}
            icon={<EventAvailableIcon />} color="#2E7D32" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Occupied" value={stats?.occupiedBeds ?? 0}
            icon={<PersonIcon />} color="#C62828" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Waiting Queue" value={stats?.patientsWaiting ?? 0}
            icon={<QueueIcon />} color="#F57C00" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Cleaning" value={stats?.cleaningBeds ?? 0}
            icon={<CleaningServicesIcon />} color="#1565C0" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Maintenance" value={stats?.maintenanceBeds ?? 0}
            icon={<BuildIcon />} color="#4E342E" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Today's Admissions" value={stats?.todayAdmissions ?? 0}
            icon={<HotelIcon />} color="#00897B" loading={isLoading} />
        </Grid>
        <Grid item xs={12} sm={6} md={4} lg={3}>
          <StatCard title="Emergency Waiting" value={stats?.emergencyPatients ?? 0}
            icon={<EmergencyIcon />} color="#C62828" loading={isLoading} />
        </Grid>
      </Grid>

      <Grid container spacing={3} sx={{ mt: 1 }}>
        <Grid item xs={12} md={5}>
          <Card component={motion.div} initial={{ opacity: 0 }} animate={{ opacity: 1 }}>
            <CardContent>
              <Typography variant="h6" gutterBottom>Bed Status Distribution</Typography>
              {statusData && <Doughnut data={statusData} options={{ responsive: true, plugins: { legend: { position: 'right' } } }} />}
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12} md={7}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>Ward Occupancy</Typography>
              {wardData && <Bar data={wardData} options={{ responsive: true, plugins: { legend: { display: false } } }} />}
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>Live Activity Feed</Typography>
              <List dense>
                {stats?.recentActivity?.map((a, i) => (
                  <ListItem key={i} divider>
                    <ListItemText
                      primary={a.description}
                      secondary={`${a.username} • ${new Date(a.timestamp).toLocaleString()}`}
                    />
                  </ListItem>
                )) || <Typography color="text.secondary">No recent activity</Typography>}
              </List>
            </CardContent>
          </Card>
        </Grid>
        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>Occupancy Progress</Typography>
              <LinearProgress variant="determinate" value={stats?.hospitalOccupancy ?? 0}
                sx={{ height: 12, borderRadius: 6 }} />
              <Typography variant="caption" color="text.secondary" sx={{ mt: 1, display: 'block' }}>
                {stats?.occupiedBeds ?? 0} occupied + {stats?.reservedBeds ?? 0} reserved of {stats?.totalBeds ?? 0} beds
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
}
