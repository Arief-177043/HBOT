import { Box, Typography, Card, CardContent, Grid } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { Chart as ChartJS, CategoryScale, LinearScale, PointElement, LineElement, BarElement, Title, Tooltip, Legend } from 'chart.js';
import { Line, Bar } from 'react-chartjs-2';
import { dashboardApi } from '../services/endpoints';
import StatCard from '../components/common/StatCard';
import TrendingUpIcon from '@mui/icons-material/TrendingUp';
import TimerIcon from '@mui/icons-material/Timer';
import WarningIcon from '@mui/icons-material/Warning';

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, BarElement, Title, Tooltip, Legend);

export default function AnalyticsPage() {
  const { data: analytics } = useQuery({
    queryKey: ['analytics'],
    queryFn: () => dashboardApi.getAnalytics().then((r) => r.data),
  });

  const { data: predictions } = useQuery({
    queryKey: ['predictions'],
    queryFn: () => dashboardApi.getPredictions().then((r) => r.data),
  });

  const trendData = analytics ? {
    labels: analytics.occupancyTrends.map((t) => t.date),
    datasets: [{ label: 'Occupancy %', data: analytics.occupancyTrends.map((t) => t.occupancyRate), borderColor: '#1565C0', tension: 0.4 }],
  } : null;

  const admissionHoursData = analytics ? {
    labels: Object.keys(analytics.peakAdmissionHours).map((h) => `${h}:00`),
    datasets: [{ label: 'Admissions', data: Object.values(analytics.peakAdmissionHours), backgroundColor: '#00897B' }],
  } : null;

  const wardUtilData = analytics ? {
    labels: Object.keys(analytics.wardUtilization),
    datasets: [{ label: 'Utilization %', data: Object.values(analytics.wardUtilization), backgroundColor: '#1565C0' }],
  } : null;

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Analytics & Predictions</Typography>

      <Grid container spacing={3} sx={{ mb: 3 }}>
        <Grid item xs={12} sm={4}>
          <StatCard title="Bed Turnover Rate" value={analytics?.bedTurnoverRate ?? 0}
            icon={<TrendingUpIcon />} color="#1565C0" />
        </Grid>
        <Grid item xs={12} sm={4}>
          <StatCard title="Avg Stay (days)" value={analytics?.averageStayDays ?? 0}
            icon={<TimerIcon />} color="#00897B" />
        </Grid>
        <Grid item xs={12} sm={4}>
          <StatCard title="Expected Bed Shortage" value={predictions?.expectedBedShortage ?? 0}
            subtitle={`Tomorrow: ${predictions?.tomorrowOccupancy ?? 0}% occupancy`}
            icon={<WarningIcon />} color="#F57C00" />
        </Grid>
      </Grid>

      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <Card><CardContent>
            <Typography variant="h6" gutterBottom>Occupancy Trends (7 days)</Typography>
            {trendData && <Line data={trendData} options={{ responsive: true }} />}
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} md={6}>
          <Card><CardContent>
            <Typography variant="h6" gutterBottom>Peak Admission Hours</Typography>
            {admissionHoursData && <Bar data={admissionHoursData} options={{ responsive: true, plugins: { legend: { display: false } } }} />}
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} md={6}>
          <Card><CardContent>
            <Typography variant="h6" gutterBottom>Ward Utilization</Typography>
            {wardUtilData && <Bar data={wardUtilData} options={{ responsive: true, indexAxis: 'y' as const, plugins: { legend: { display: false } } }} />}
          </CardContent></Card>
        </Grid>
        <Grid item xs={12} md={6}>
          <Card><CardContent>
            <Typography variant="h6" gutterBottom>Predictive Analytics</Typography>
            <Typography variant="body2" color="text.secondary" gutterBottom>
              Methodology: {predictions?.methodology}
            </Typography>
            <Typography variant="body1">Tomorrow Occupancy: <strong>{predictions?.tomorrowOccupancy}%</strong></Typography>
            <Typography variant="body1">ICU Demand: <strong>{predictions?.icuDemand}%</strong></Typography>
            <Typography variant="body1">Expected Shortage: <strong>{predictions?.expectedBedShortage} beds</strong></Typography>
          </CardContent></Card>
        </Grid>
      </Grid>
    </Box>
  );
}
