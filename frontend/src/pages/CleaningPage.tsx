import { Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Button, Grid } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { cleaningApi } from '../services/endpoints';
import StatCard from '../components/common/StatCard';
import CleaningServicesIcon from '@mui/icons-material/CleaningServices';

export default function CleaningPage() {
  const queryClient = useQueryClient();
  const { data: pending = [] } = useQuery({ queryKey: ['cleaning-pending'], queryFn: () => cleaningApi.getPending().then((r) => r.data) });
  const { data: logs = [] } = useQuery({ queryKey: ['cleaning-logs'], queryFn: () => cleaningApi.getLogs().then((r) => r.data) });
  const { data: avgDuration } = useQuery({ queryKey: ['cleaning-avg'], queryFn: () => cleaningApi.getAverageDuration().then((r) => r.data) });

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['cleaning-pending', 'cleaning-logs', 'beds', 'dashboard'] });

  const startMutation = useMutation({ mutationFn: (bedId: string) => cleaningApi.start(bedId), onSuccess: invalidate });
  const disinfectMutation = useMutation({ mutationFn: (bedId: string) => cleaningApi.disinfect(bedId), onSuccess: invalidate });
  const inspectMutation = useMutation({ mutationFn: (bedId: string) => cleaningApi.inspect(bedId), onSuccess: invalidate });
  const completeMutation = useMutation({ mutationFn: (bedId: string) => cleaningApi.complete(bedId), onSuccess: invalidate });

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Cleaning Management</Typography>
      <Grid container spacing={3} sx={{ mb: 3 }}>
        <Grid item xs={12} sm={4}>
          <StatCard title="Pending Cleaning" value={pending.length} icon={<CleaningServicesIcon />} color="#1565C0" />
        </Grid>
        <Grid item xs={12} sm={4}>
          <StatCard title="Avg Duration (min)" value={avgDuration?.toFixed(0) || '0'} icon={<CleaningServicesIcon />} color="#00897B" />
        </Grid>
        <Grid item xs={12} sm={4}>
          <StatCard title="Total Logs" value={logs.length} icon={<CleaningServicesIcon />} color="#F57C00" />
        </Grid>
      </Grid>

      <Typography variant="h6" gutterBottom>Pending Tasks</Typography>
      <Card sx={{ mb: 3 }}>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Bed</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Started</TableCell>
                <TableCell>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {pending.map((log: { id: string; bed: { id: string; bedNumber: string }; status: string; startedAt: string }) => (
                <TableRow key={log.id}>
                  <TableCell>{log.bed?.bedNumber}</TableCell>
                  <TableCell>{log.status}</TableCell>
                  <TableCell>{new Date(log.startedAt).toLocaleString()}</TableCell>
                  <TableCell>
                    <Button size="small" onClick={() => startMutation.mutate(log.bed.id)} sx={{ mr: 1 }}>Clean</Button>
                    <Button size="small" onClick={() => disinfectMutation.mutate(log.bed.id)} sx={{ mr: 1 }}>Disinfect</Button>
                    <Button size="small" onClick={() => inspectMutation.mutate(log.bed.id)} sx={{ mr: 1 }}>Inspect</Button>
                    <Button size="small" variant="contained" onClick={() => completeMutation.mutate(log.bed.id)}>Complete</Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>

      <Typography variant="h6" gutterBottom>Cleaning Logs</Typography>
      <Card>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Bed</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Duration (min)</TableCell>
                <TableCell>Completed</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {logs.slice(0, 20).map((log: { id: string; bed: { bedNumber: string }; status: string; durationMinutes?: number; completedAt?: string }) => (
                <TableRow key={log.id}>
                  <TableCell>{log.bed?.bedNumber}</TableCell>
                  <TableCell>{log.status}</TableCell>
                  <TableCell>{log.durationMinutes || '—'}</TableCell>
                  <TableCell>{log.completedAt ? new Date(log.completedAt).toLocaleString() : 'In Progress'}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>
    </Box>
  );
}
