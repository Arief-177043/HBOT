import { useState } from 'react';
import {
  Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TablePagination, TextField, MenuItem, Chip,
} from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { bedApi } from '../services/endpoints';
import BedStatusChip from '../components/common/BedStatusChip';
import type { BedStatus } from '../types';

const statuses: BedStatus[] = ['FREE', 'OCCUPIED', 'RESERVED', 'CLEANING', 'DISINFECTING', 'INSPECTION', 'MAINTENANCE', 'BLOCKED'];

export default function BedsPage() {
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  const { data: beds = [], isLoading } = useQuery({
    queryKey: ['beds', status],
    queryFn: () => bedApi.getAll(status ? { status } : undefined).then((r) => r.data),
  });

  const paginated = beds.slice(page * rowsPerPage, page * rowsPerPage + rowsPerPage);

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Bed Management</Typography>
      <Box sx={{ display: 'flex', gap: 2, mb: 3 }}>
        <TextField select label="Filter by Status" value={status} onChange={(e) => setStatus(e.target.value)}
          sx={{ minWidth: 200 }} size="small">
          <MenuItem value="">All Statuses</MenuItem>
          {statuses.map((s) => <MenuItem key={s} value={s}>{s}</MenuItem>)}
        </TextField>
        <Chip label={`${beds.length} beds`} color="primary" />
      </Box>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Bed Number</TableCell>
                <TableCell>Ward</TableCell>
                <TableCell>Room</TableCell>
                <TableCell>Type</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Patient</TableCell>
                <TableCell>Equipment</TableCell>
                <TableCell>Updated</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                <TableRow><TableCell colSpan={8}>Loading...</TableCell></TableRow>
              ) : paginated.map((bed) => (
                <TableRow key={bed.id} hover>
                  <TableCell><strong>{bed.bedNumber}</strong></TableCell>
                  <TableCell>{bed.wardName}</TableCell>
                  <TableCell>{bed.roomNumber}</TableCell>
                  <TableCell><Chip label={bed.bedType} size="small" /></TableCell>
                  <TableCell><BedStatusChip status={bed.status} /></TableCell>
                  <TableCell>{bed.patientName || bed.reservationPatientName || '—'}</TableCell>
                  <TableCell>{bed.equipment?.length || 0} items</TableCell>
                  <TableCell>{new Date(bed.updatedAt).toLocaleString()}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
        <TablePagination
          component="div" count={beds.length} page={page} onPageChange={(_, p) => setPage(p)}
          rowsPerPage={rowsPerPage} onRowsPerPageChange={(e) => { setRowsPerPage(+e.target.value); setPage(0); }}
        />
      </Card>
    </Box>
  );
}
