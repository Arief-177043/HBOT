import { useState } from 'react';
import {
  Box, Typography, Card, Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Button, Dialog, DialogTitle, DialogContent, DialogActions, TextField, MenuItem, Chip, Alert, Snackbar,
} from '@mui/material';
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import LocalHospitalIcon from '@mui/icons-material/LocalHospital';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { patientApi } from '../services/endpoints';
import type { Patient } from '../types';

export default function PatientsPage() {
  const queryClient = useQueryClient();
  const [open, setOpen] = useState(false);
  const [snack, setSnack] = useState('');
  const [form, setForm] = useState({
    firstName: '', lastName: '', mrn: '', dateOfBirth: '', gender: 'MALE',
    disease: '', emergency: false, icuRequired: false, isolationRequired: false,
  });

  const { data: patients = [], isLoading } = useQuery({
    queryKey: ['patients'],
    queryFn: () => patientApi.getAll().then((r) => r.data),
  });

  const createMutation = useMutation({
    mutationFn: (data: Partial<Patient>) => patientApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['patients'] });
      setOpen(false);
      setSnack('Patient registered successfully');
    },
  });

  const admitMutation = useMutation({
    mutationFn: (id: string) => patientApi.smartAdmit(id),
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['patients', 'beds', 'admissions', 'dashboard'] });
      setSnack(`Admitted to bed ${res.data.bedNumber} (${res.data.allocationConfidence?.toFixed(0)}% confidence)`);
    },
    onError: (err: { response?: { data?: { message?: string } } }) => {
      setSnack(err.response?.data?.message || 'Admission failed - added to waiting queue');
    },
  });

  return (
    <Box>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 3 }}>
        <Typography variant="h4" fontWeight={700}>Patients</Typography>
        <Button variant="contained" startIcon={<PersonAddIcon />} onClick={() => setOpen(true)}>
          Register Patient
        </Button>
      </Box>

      <Card>
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>MRN</TableCell>
                <TableCell>Name</TableCell>
                <TableCell>Age</TableCell>
                <TableCell>Disease</TableCell>
                <TableCell>Priority</TableCell>
                <TableCell>Flags</TableCell>
                <TableCell>Queue</TableCell>
                <TableCell>Actions</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                <TableRow><TableCell colSpan={8}>Loading...</TableCell></TableRow>
              ) : patients.map((p) => (
                <TableRow key={p.id} hover>
                  <TableCell>{p.mrn}</TableCell>
                  <TableCell><strong>{p.fullName}</strong></TableCell>
                  <TableCell>{p.age}</TableCell>
                  <TableCell>{p.disease}</TableCell>
                  <TableCell><Chip label={p.priority} size="small" color={p.emergency ? 'error' : 'default'} /></TableCell>
                  <TableCell>
                    {p.emergency && <Chip label="ER" size="small" color="error" sx={{ mr: 0.5 }} />}
                    {p.icuRequired && <Chip label="ICU" size="small" color="warning" sx={{ mr: 0.5 }} />}
                    {p.isolationRequired && <Chip label="ISO" size="small" />}
                  </TableCell>
                  <TableCell>{p.inWaitingQueue ? 'Yes' : 'No'}</TableCell>
                  <TableCell>
                    <Button size="small" variant="outlined" startIcon={<LocalHospitalIcon />}
                      onClick={() => admitMutation.mutate(p.id)} disabled={admitMutation.isPending}>
                      Smart Admit
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      </Card>

      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Register New Patient</DialogTitle>
        <DialogContent>
          <TextField fullWidth label="First Name" margin="dense" value={form.firstName}
            onChange={(e) => setForm({ ...form, firstName: e.target.value })} />
          <TextField fullWidth label="Last Name" margin="dense" value={form.lastName}
            onChange={(e) => setForm({ ...form, lastName: e.target.value })} />
          <TextField fullWidth label="MRN" margin="dense" value={form.mrn}
            onChange={(e) => setForm({ ...form, mrn: e.target.value })} />
          <TextField fullWidth label="Date of Birth" type="date" margin="dense" InputLabelProps={{ shrink: true }}
            value={form.dateOfBirth} onChange={(e) => setForm({ ...form, dateOfBirth: e.target.value })} />
          <TextField select fullWidth label="Gender" margin="dense" value={form.gender}
            onChange={(e) => setForm({ ...form, gender: e.target.value })}>
            <MenuItem value="MALE">Male</MenuItem>
            <MenuItem value="FEMALE">Female</MenuItem>
            <MenuItem value="OTHER">Other</MenuItem>
          </TextField>
          <TextField fullWidth label="Disease" margin="dense" value={form.disease}
            onChange={(e) => setForm({ ...form, disease: e.target.value })} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={() => createMutation.mutate(form)}>Register</Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={!!snack} autoHideDuration={5000} onClose={() => setSnack('')}>
        <Alert severity="info">{snack}</Alert>
      </Snackbar>
    </Box>
  );
}
