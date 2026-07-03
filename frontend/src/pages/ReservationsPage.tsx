import { Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Button } from '@mui/material';
import CancelIcon from '@mui/icons-material/Cancel';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { reservationApi } from '../services/endpoints';

export default function ReservationsPage() {
  const queryClient = useQueryClient();
  const { data: reservations = [], isLoading } = useQuery({
    queryKey: ['reservations'],
    queryFn: () => reservationApi.getActive().then((r) => r.data),
  });

  const cancelMutation = useMutation({
    mutationFn: (id: string) => reservationApi.cancel(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['reservations', 'beds'] }),
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Bed Reservations</Typography>
      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Bed</TableCell>
                <TableCell>Ward</TableCell>
                <TableCell>Patient</TableCell>
                <TableCell>Reserved At</TableCell>
                <TableCell>Expires At</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                <TableRow><TableCell colSpan={7}>Loading...</TableCell></TableRow>
              ) : reservations.map((r) => (
                <TableRow key={r.id} hover>
                  <TableCell>{r.bedNumber}</TableCell>
                  <TableCell>{r.wardName}</TableCell>
                  <TableCell><strong>{r.patientName}</strong></TableCell>
                  <TableCell>{new Date(r.reservedAt).toLocaleString()}</TableCell>
                  <TableCell>{new Date(r.expiresAt).toLocaleString()}</TableCell>
                  <TableCell>{r.status}</TableCell>
                  <TableCell>
                    <Button size="small" color="error" startIcon={<CancelIcon />}
                      onClick={() => cancelMutation.mutate(r.id)}>Cancel</Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>
    </Box>
  );
}
