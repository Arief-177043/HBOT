import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Box, Typography, TextField, Card, CardContent, List, ListItem, ListItemText, Chip, InputAdornment } from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '../services/endpoints';

export default function SearchPage() {
  const [params] = useSearchParams();
  const [query, setQuery] = useState(params.get('q') || '');

  const { data, isLoading } = useQuery({
    queryKey: ['search', query],
    queryFn: () => dashboardApi.search(query).then((r) => r.data),
    enabled: query.length >= 2,
  });

  return (
    <Box>
      <Typography variant="h4" gutterBottom fontWeight={700}>Global Search</Typography>
      <TextField fullWidth placeholder="Search patients, doctors, beds, wards, equipment..."
        value={query} onChange={(e) => setQuery(e.target.value)} sx={{ mb: 3 }}
        InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon /></InputAdornment> }} />

      {isLoading && <Typography>Searching...</Typography>}

      {data && (
        <Box sx={{ display: 'grid', gap: 2 }}>
          {['patients', 'doctors', 'beds', 'wards', 'equipment'].map((category) => {
            const items = (data as Record<string, unknown[]>)[category];
            if (!items?.length) return null;
            return (
              <Card key={category}>
                <CardContent>
                  <Typography variant="h6" gutterBottom sx={{ textTransform: 'capitalize' }}>
                    {category} <Chip label={items.length} size="small" />
                  </Typography>
                  <List dense>
                    {(items as Record<string, string>[]).map((item, i) => (
                      <ListItem key={i}>
                        <ListItemText
                          primary={item.fullName || item.name || item.bedNumber || item.username}
                          secondary={item.mrn || item.wardName || item.serialNumber || item.email}
                        />
                      </ListItem>
                    ))}
                  </List>
                </CardContent>
              </Card>
            );
          })}
        </Box>
      )}
    </Box>
  );
}
