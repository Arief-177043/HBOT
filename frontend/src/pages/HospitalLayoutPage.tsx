import { Box, Typography, Card, CardContent, Grid, Chip, Tooltip, Skeleton } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { motion } from 'framer-motion';
import { dashboardApi } from '../services/endpoints';
import BedStatusChip, { statusColors } from '../components/common/BedStatusChip';
import type { Bed, BedStatus } from '../types';

export default function HospitalLayoutPage() {
  const { data: layout, isLoading } = useQuery({
    queryKey: ['layout'],
    queryFn: () => dashboardApi.getLayout().then((r) => r.data),
  });

  if (isLoading) {
    return <Skeleton variant="rectangular" height={400} />;
  }

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>
        Hospital Digital Twin
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        {layout?.hospitalName} — Interactive floor plan with real-time bed status
      </Typography>

      {layout?.floors?.map((floor) => (
        <Card key={floor.id} sx={{ mb: 3 }} component={motion.div} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }}>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              Floor {floor.floorNumber}: {floor.name}
            </Typography>
            {floor.wards.map((ward) => (
              <Box key={ward.id} sx={{ mb: 3 }}>
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mb: 2 }}>
                  <Typography variant="subtitle1" fontWeight={600}>{ward.name}</Typography>
                  <Chip label={ward.wardType} size="small" color="primary" variant="outlined" />
                  <Chip label={`Capacity: ${ward.capacity}`} size="small" />
                </Box>
                <Grid container spacing={2}>
                  {ward.rooms.map((room) => (
                    <Grid item xs={12} sm={6} md={4} lg={3} key={room.id}>
                      <Card variant="outlined" sx={{ bgcolor: 'action.hover' }}>
                        <CardContent sx={{ p: 2, '&:last-child': { pb: 2 } }}>
                          <Typography variant="subtitle2" fontWeight={600} gutterBottom>
                            Room {room.roomNumber}
                          </Typography>
                          <Grid container spacing={1}>
                            {room.beds.map((bed: Bed) => (
                              <Grid item xs={6} key={bed.id}>
                                <Tooltip title={
                                  <Box>
                                    <div>Status: {bed.status}</div>
                                    {bed.patientName && <div>Patient: {bed.patientName}</div>}
                                    {bed.reservationPatientName && <div>Reserved: {bed.reservationPatientName}</div>}
                                  </Box>
                                }>
                                  <Box sx={{
                                    p: 1, borderRadius: 1, textAlign: 'center',
                                    border: `2px solid ${statusColors[bed.status as BedStatus]}`,
                                    bgcolor: `${statusColors[bed.status as BedStatus]}10`,
                                    cursor: 'pointer',
                                  }}>
                                    <Typography variant="caption" fontWeight={700}>{bed.bedNumber}</Typography>
                                    <BedStatusChip status={bed.status as BedStatus} size="small" showLabel={false} />
                                  </Box>
                                </Tooltip>
                              </Grid>
                            ))}
                          </Grid>
                        </CardContent>
                      </Card>
                    </Grid>
                  ))}
                </Grid>
              </Box>
            ))}
          </CardContent>
        </Card>
      ))}
    </Box>
  );
}
