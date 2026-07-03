import { Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Button } from '@mui/material';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { maintenanceApi } from '../services/endpoints';

export default function MaintenancePage() {
  const queryClient = useQueryClient();
  const { data: pending = [] } = useQuery({ queryKey: ['maintenance-pending'], queryFn: () => maintenanceApi.getPending().then((r) => r.data) });
  const { data: history = [] } = useQuery({ queryKey: ['maintenance-history'], queryFn: () => maintenanceApi.getHistory().then((r) => r.data) });

  const completeMutation = useMutation({
    mutationFn: ({ bedId, resolution }: { bedId: string; resolution: string }) => maintenanceApi.complete(bedId, resolution),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['maintenance-pending', 'maintenance-history', 'beds'] }),
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Maintenance Management</Typography>

      <Typography variant="h6" gutterBottom sx={{ mt: 2 }}>Pending Maintenance</Typography>
      <Card sx={{ mb: 3 }}>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Bed</TableCell>
                <TableCell>Reason</TableCell>
                <TableCell>Engineer</TableCell>
                <TableCell>Expected Completion</TableCell>
                <TableCell>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {pending.map((log: { id: string; bed: { id: string; bedNumber: string }; reason: string; engineer?: { fullName: string }; expectedCompletion?: string }) => (
                <TableRow key={log.id}>
                  <TableCell>{log.bed?.bedNumber}</TableCell>
                  <TableCell>{log.reason}</TableCell>
                  <TableCell>{log.engineer?.fullName || '—'}</TableCell>
                  <TableCell>{log.expectedCompletion ? new Date(log.expectedCompletion).toLocaleString() : '—'}</TableCell>
                  <TableCell>
                    <Button size="small" variant="contained"
                      onClick={() => completeMutation.mutate({ bedId: log.bed.id, resolution: 'Issue resolved' })}>
                      Complete
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>

      <Typography variant="h6" gutterBottom>Maintenance History</Typography>
      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Bed</TableCell>
                <TableCell>Reason</TableCell>
                <TableCell>Resolution</TableCell>
                <TableCell>Completed</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {history.filter((l: { completed: boolean }) => l.completed).slice(0, 20).map((log: { id: string; bed: { bedNumber: string }; reason: string; resolution?: string; completedAt?: string }) => (
                <TableRow key={log.id}>
                  <TableCell>{log.bed?.bedNumber}</TableCell>
                  <TableCell>{log.reason}</TableCell>
                  <TableCell>{log.resolution}</TableCell>
                  <TableCell>{log.completedAt ? new Date(log.completedAt).toLocaleString() : '—'}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>
    </Box>
  );
}
