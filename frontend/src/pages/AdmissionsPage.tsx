import { Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Button, Chip } from '@mui/material';
import ExitToAppIcon from '@mui/icons-material/ExitToApp';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { admissionApi } from '../services/endpoints';

export default function AdmissionsPage() {
  const queryClient = useQueryClient();
  const { data: admissions = [], isLoading } = useQuery({
    queryKey: ['admissions'],
    queryFn: () => admissionApi.getActive().then((r) => r.data),
  });

  const dischargeMutation = useMutation({
    mutationFn: (id: string) => admissionApi.discharge(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admissions', 'beds', 'dashboard'] });
    },
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Active Admissions</Typography>
      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Patient</TableCell>
                <TableCell>Bed</TableCell>
                <TableCell>Ward</TableCell>
                <TableCell>Admitted</TableCell>
                <TableCell>Confidence</TableCell>
                <TableCell>Reasoning</TableCell>
                <TableCell>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                <TableRow><TableCell colSpan={7}>Loading...</TableCell></TableRow>
              ) : admissions.map((a) => (
                <TableRow key={a.id} hover>
                  <TableCell><strong>{a.patientName}</strong></TableCell>
                  <TableCell>{a.bedNumber}</TableCell>
                  <TableCell>{a.wardName}</TableCell>
                  <TableCell>{new Date(a.admissionDate).toLocaleString()}</TableCell>
                  <TableCell>
                    {a.allocationConfidence && (
                      <Chip label={`${a.allocationConfidence.toFixed(0)}%`} size="small" color="primary" />
                    )}
                  </TableCell>
                  <TableCell sx={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis' }}>
                    {a.allocationReasoning}
                  </TableCell>
                  <TableCell>
                    <Button size="small" color="warning" variant="outlined" startIcon={<ExitToAppIcon />}
                      onClick={() => dischargeMutation.mutate(a.id)}>
                      Discharge
                    </Button>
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
