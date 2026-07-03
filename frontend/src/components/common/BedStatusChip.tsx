import { Box, Typography, Tooltip } from '@mui/material';
import type { BedStatus } from '../../types';

const statusColors: Record<BedStatus, string> = {
  FREE: '#2E7D32',
  OCCUPIED: '#C62828',
  RESERVED: '#F57C00',
  CLEANING: '#1565C0',
  DISINFECTING: '#6A1B9A',
  INSPECTION: '#00838F',
  MAINTENANCE: '#4E342E',
  BLOCKED: '#616161',
};

interface BedStatusChipProps {
  status: BedStatus;
  size?: 'small' | 'medium';
  showLabel?: boolean;
}

export default function BedStatusChip({ status, size = 'medium', showLabel = true }: BedStatusChipProps) {
  const color = statusColors[status] || '#616161';
  const dim = size === 'small' ? 12 : 16;

  return (
    <Tooltip title={status}>
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
        <Box sx={{ width: dim, height: dim, borderRadius: '50%', bgcolor: color, flexShrink: 0 }} />
        {showLabel && (
          <Typography variant="caption" fontWeight={600} sx={{ color }}>
            {status.replace('_', ' ')}
          </Typography>
        )}
      </Box>
    </Tooltip>
  );
}

export { statusColors };
