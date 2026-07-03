import { Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Chip } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { queueApi } from '../services/endpoints';

export default function WaitingQueuePage() {
  const { data: patients = [], isLoading } = useQuery({
    queryKey: ['queue'],
    queryFn: () => queueApi.getWaiting().then((r) => r.data),
    refetchInterval: 15000,
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Smart Waiting Queue</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Priority-ordered queue — patients auto-allocated when beds become available
      </Typography>
      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Priority</TableCell>
                <TableCell>Patient</TableCell>
                <TableCell>MRN</TableCell>
                <TableCell>Disease</TableCell>
                <TableCell>Age</TableCell>
                <TableCell>Requirements</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                <TableRow><TableCell colSpan={6}>Loading...</TableCell></TableRow>
              ) : patients.length === 0 ? (
                <TableRow><TableCell colSpan={6}>No patients in waiting queue</TableCell></TableRow>
              ) : patients.map((p, i) => (
                <TableRow key={p.id} hover>
                  <TableCell>
                    <Chip label={`#${i + 1} ${p.priority}`} color={p.emergency ? 'error' : 'default'} size="small" />
                  </TableCell>
                  <TableCell><strong>{p.fullName}</strong></TableCell>
                  <TableCell>{p.mrn}</TableCell>
                  <TableCell>{p.disease}</TableCell>
                  <TableCell>{p.age}</TableCell>
                  <TableCell>
                    {p.icuRequired && <Chip label="ICU" size="small" sx={{ mr: 0.5 }} />}
                    {p.isolationRequired && <Chip label="Isolation" size="small" />}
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
