import {
  Drawer,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Box,
} from '@mui/material'
import DashboardIcon from '@mui/icons-material/Dashboard'
import PeopleIcon from '@mui/icons-material/People'
import SecurityIcon from '@mui/icons-material/Security'
import LockIcon from '@mui/icons-material/Lock'
import FitnessCenterIcon from '@mui/icons-material/FitnessCenter'
import EventIcon from '@mui/icons-material/Event'
import InsightsIcon from '@mui/icons-material/Insights'
import AdminPanelSettingsIcon from '@mui/icons-material/AdminPanelSettings'
import SportsIcon from '@mui/icons-material/Sports'
import NotificationsIcon from '@mui/icons-material/Notifications'
import type { ReactNode } from 'react'
import { NavLink } from 'react-router-dom'
import { useAppSelector } from '@/hooks/useAppDispatch'
import { hasPermission, hasRole } from '@/utils/auth'

import { DRAWER_WIDTH } from './constants'

interface NavItem {
  label: string
  path: string
  icon: ReactNode
  visible: boolean
}

interface AppSidebarProps {
  mobileOpen: boolean
  onClose: () => void
}

export function AppSidebar({ mobileOpen, onClose }: AppSidebarProps) {
  const { role, permissions } = useAppSelector((state) => state.auth)

  const items: NavItem[] = [
    {
      label: 'Dashboard',
      path: '/',
      icon: <DashboardIcon />,
      visible: true,
    },
    {
      label: 'Ejercicios',
      path: '/ejercicios',
      icon: <FitnessCenterIcon />,
      visible: hasPermission(permissions, ['READ_EJERCICIOS']),
    },
    {
      label: 'Rutinas',
      path: '/rutinas',
      icon: <SportsIcon />,
      visible: hasPermission(permissions, ['READ_RUTINAS', 'WRITE_RUTINAS']),
    },
    {
      label: 'Progreso',
      path: '/progreso',
      icon: <InsightsIcon />,
      visible: hasRole(role, ['USUARIO']) && hasPermission(permissions, ['READ_PROGRESO', 'WRITE_PROGRESO']),
    },
    {
      label: 'Mensajes',
      path: '/mensajes',
      icon: <NotificationsIcon />,
      visible: hasRole(role, ['USUARIO']),
    },
    {
      label: 'Eventos',
      path: '/eventos',
      icon: <EventIcon />,
      visible: hasPermission(permissions, ['READ_EVENTOS']),
    },
    {
      label: 'Entrenador',
      path: '/entrenador',
      icon: <SportsIcon />,
      visible: hasRole(role, ['ADMIN', 'ENTRENADOR']),
    },
    {
      label: 'Usuarios',
      path: '/usuarios',
      icon: <PeopleIcon />,
      visible:
        hasRole(role, ['ADMIN', 'ENTRENADOR']) ||
        hasPermission(permissions, ['READ_USERS', 'WRITE_USERS']),
    },
    {
      label: 'Admin',
      path: '/admin',
      icon: <AdminPanelSettingsIcon />,
      visible: hasRole(role, ['ADMIN']),
    },
    {
      label: 'Roles',
      path: '/roles',
      icon: <SecurityIcon />,
      visible: hasRole(role, ['ADMIN']),
    },
    {
      label: 'Permisos',
      path: '/permisos',
      icon: <LockIcon />,
      visible: hasRole(role, ['ADMIN']),
    },
  ]

  const content = (
    <>
      <Toolbar />
      <Box sx={{ overflow: 'auto', py: 1 }}>
        <List>
          {items
            .filter((item) => item.visible)
            .map((item) => (
              <ListItemButton
                key={item.path}
                component={NavLink}
                to={item.path}
                end={item.path === '/'}
                onClick={onClose}
                sx={{
                  mx: 1,
                  borderRadius: 2,
                  '&.active': {
                    bgcolor: 'primary.main',
                    color: 'primary.contrastText',
                    '& .MuiListItemIcon-root': { color: 'inherit' },
                  },
                }}
              >
                <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
                <ListItemText primary={item.label} />
              </ListItemButton>
            ))}
        </List>
      </Box>
    </>
  )

  return (
    <Drawer
      variant="temporary"
      open={mobileOpen}
      onClose={onClose}
      ModalProps={{ keepMounted: true }}
      sx={{
        display: { xs: 'block', sm: 'none' },
        '& .MuiDrawer-paper': {
          width: DRAWER_WIDTH,
          boxSizing: 'border-box',
          borderRight: '1px solid',
          borderColor: 'divider',
        },
      }}
    >
      {content}
    </Drawer>
  )
}

export function DesktopSidebar() {
  const noop = () => undefined
  return (
    <Drawer
      variant="permanent"
      sx={{
        display: { xs: 'none', sm: 'block' },
        width: DRAWER_WIDTH,
        flexShrink: 0,
        '& .MuiDrawer-paper': {
          width: DRAWER_WIDTH,
          boxSizing: 'border-box',
          borderRight: '1px solid',
          borderColor: 'divider',
        },
      }}
    >
      <AppSidebarContent onClose={noop} />
    </Drawer>
  )
}

function AppSidebarContent({ onClose }: { onClose: () => void }) {
  const { role, permissions } = useAppSelector((state) => state.auth)

  const items: NavItem[] = [
    { label: 'Dashboard', path: '/', icon: <DashboardIcon />, visible: true },
    {
      label: 'Ejercicios',
      path: '/ejercicios',
      icon: <FitnessCenterIcon />,
      visible: hasPermission(permissions, ['READ_EJERCICIOS']),
    },
    {
      label: 'Rutinas',
      path: '/rutinas',
      icon: <SportsIcon />,
      visible: hasPermission(permissions, ['READ_RUTINAS', 'WRITE_RUTINAS']),
    },
    {
      label: 'Progreso',
      path: '/progreso',
      icon: <InsightsIcon />,
      visible: hasRole(role, ['USUARIO']) && hasPermission(permissions, ['READ_PROGRESO', 'WRITE_PROGRESO']),
    },
    {
      label: 'Mensajes',
      path: '/mensajes',
      icon: <NotificationsIcon />,
      visible: hasRole(role, ['USUARIO']),
    },
    {
      label: 'Eventos',
      path: '/eventos',
      icon: <EventIcon />,
      visible: hasPermission(permissions, ['READ_EVENTOS']),
    },
    {
      label: 'Entrenador',
      path: '/entrenador',
      icon: <SportsIcon />,
      visible: hasRole(role, ['ADMIN', 'ENTRENADOR']),
    },
    {
      label: 'Usuarios',
      path: '/usuarios',
      icon: <PeopleIcon />,
      visible:
        hasRole(role, ['ADMIN', 'ENTRENADOR']) ||
        hasPermission(permissions, ['READ_USERS', 'WRITE_USERS']),
    },
    {
      label: 'Admin',
      path: '/admin',
      icon: <AdminPanelSettingsIcon />,
      visible: hasRole(role, ['ADMIN']),
    },
    { label: 'Roles', path: '/roles', icon: <SecurityIcon />, visible: hasRole(role, ['ADMIN']) },
    { label: 'Permisos', path: '/permisos', icon: <LockIcon />, visible: hasRole(role, ['ADMIN']) },
  ]

  return (
    <>
      <Toolbar />
      <Box sx={{ overflow: 'auto', py: 1 }}>
        <List>
          {items
            .filter((item) => item.visible)
            .map((item) => (
              <ListItemButton
                key={item.path}
                component={NavLink}
                to={item.path}
                end={item.path === '/'}
                onClick={onClose}
                sx={{
                  mx: 1,
                  borderRadius: 2,
                  '&.active': {
                    bgcolor: 'primary.main',
                    color: 'primary.contrastText',
                    '& .MuiListItemIcon-root': { color: 'inherit' },
                  },
                }}
              >
                <ListItemIcon sx={{ minWidth: 40 }}>{item.icon}</ListItemIcon>
                <ListItemText primary={item.label} />
              </ListItemButton>
            ))}
        </List>
      </Box>
    </>
  )
}
