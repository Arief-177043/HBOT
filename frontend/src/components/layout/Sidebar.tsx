import { Box, Drawer, List, ListItemButton, ListItemIcon, ListItemText, Toolbar, Typography, useTheme, useMediaQuery } from '@mui/material';
import { useNavigate, useLocation } from 'react-router-dom';
import DashboardIcon from '@mui/icons-material/Dashboard';
import HotelIcon from '@mui/icons-material/Hotel';
import MapIcon from '@mui/icons-material/Map';
import PeopleIcon from '@mui/icons-material/People';
import LocalHospitalIcon from '@mui/icons-material/LocalHospital';
import EventSeatIcon from '@mui/icons-material/EventSeat';
import CleaningServicesIcon from '@mui/icons-material/CleaningServices';
import BuildIcon from '@mui/icons-material/Build';
import AnalyticsIcon from '@mui/icons-material/Analytics';
import SearchIcon from '@mui/icons-material/Search';
import PersonIcon from '@mui/icons-material/Person';
import QueueIcon from '@mui/icons-material/Queue';

const DRAWER_WIDTH = 260;

const menuItems = [
  { path: '/', label: 'Dashboard', icon: <DashboardIcon /> },
  { path: '/layout', label: 'Hospital Layout', icon: <MapIcon /> },
  { path: '/beds', label: 'Beds', icon: <HotelIcon /> },
  { path: '/patients', label: 'Patients', icon: <PeopleIcon /> },
  { path: '/admissions', label: 'Admissions', icon: <LocalHospitalIcon /> },
  { path: '/queue', label: 'Waiting Queue', icon: <QueueIcon /> },
  { path: '/reservations', label: 'Reservations', icon: <EventSeatIcon /> },
  { path: '/cleaning', label: 'Cleaning', icon: <CleaningServicesIcon /> },
  { path: '/maintenance', label: 'Maintenance', icon: <BuildIcon /> },
  { path: '/analytics', label: 'Analytics', icon: <AnalyticsIcon /> },
  { path: '/search', label: 'Search', icon: <SearchIcon /> },
  { path: '/profile', label: 'Profile', icon: <PersonIcon /> },
];

interface SidebarProps {
  mobileOpen: boolean;
  onClose: () => void;
}

export default function Sidebar({ mobileOpen, onClose }: SidebarProps) {
  const navigate = useNavigate();
  const location = useLocation();
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('md'));

  const drawer = (
    <Box>
      <Toolbar sx={{ px: 2 }}>
        <LocalHospitalIcon sx={{ color: 'primary.main', mr: 1 }} />
        <Box>
          <Typography variant="subtitle1" fontWeight={700} color="primary">
            IntelliBed AI
          </Typography>
          <Typography variant="caption" color="text.secondary">
            Bed Intelligence Platform
          </Typography>
        </Box>
      </Toolbar>
      <List sx={{ px: 1 }}>
        {menuItems.map((item) => (
          <ListItemButton
            key={item.path}
            selected={location.pathname === item.path}
            onClick={() => {
              navigate(item.path);
              if (isMobile) onClose();
            }}
            sx={{ borderRadius: 2, mb: 0.5 }}
          >
            <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
    </Box>
  );

  return (
    <Box component="nav" sx={{ width: { md: DRAWER_WIDTH }, flexShrink: { md: 0 } }}>
      {isMobile ? (
        <Drawer variant="temporary" open={mobileOpen} onClose={onClose}
          ModalProps={{ keepMounted: true }}
          sx={{ '& .MuiDrawer-paper': { width: DRAWER_WIDTH } }}>
          {drawer}
        </Drawer>
      ) : (
        <Drawer variant="permanent"
          sx={{ '& .MuiDrawer-paper': { width: DRAWER_WIDTH, borderRight: '1px solid', borderColor: 'divider' } }}
          open>
          {drawer}
        </Drawer>
      )}
    </Box>
  );
}

export { DRAWER_WIDTH };
