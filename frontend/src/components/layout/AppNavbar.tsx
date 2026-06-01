import {
  AppBar,
  Toolbar,
  Typography,
  Button,
  Box,
  Chip,
  IconButton,
} from '@mui/material'
import FitnessCenterIcon from '@mui/icons-material/FitnessCenter'
import LogoutIcon from '@mui/icons-material/Logout'
import MenuIcon from '@mui/icons-material/Menu'
import { useNavigate } from 'react-router-dom'
import { useAppDispatch, useAppSelector } from '@/hooks/useAppDispatch'
import { logout } from '@/store/authSlice'
import { DRAWER_WIDTH } from './constants'

interface AppNavbarProps {
  onMenuClick: () => void
}

export function AppNavbar({ onMenuClick }: AppNavbarProps) {
  const navigate = useNavigate()
  const dispatch = useAppDispatch()
  const { email, role } = useAppSelector((state) => state.auth)

  const handleLogout = () => {
    dispatch(logout())
    void navigate('/login')
  }

  return (
    <AppBar
      position="fixed"
      elevation={0}
      sx={{
        width: { sm: `calc(100% - ${DRAWER_WIDTH}px)` },
        ml: { sm: `${DRAWER_WIDTH}px` },
      }}
    >
      <Toolbar>
        <IconButton
          color="inherit"
          edge="start"
          onClick={onMenuClick}
          sx={{ mr: 1, display: { sm: 'none' } }}
          aria-label="abrir navegacion"
        >
          <MenuIcon />
        </IconButton>
        <FitnessCenterIcon sx={{ mr: 1 }} />
        <Typography variant="h6" sx={{ flexGrow: 1, fontWeight: 700 }}>
          Fitness Icesi
        </Typography>
        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 2,
            flexWrap: 'wrap',
          }}
        >
          {role && <Chip label={role} size="small" color="secondary" />}
          <Typography variant="body2" sx={{ display: { xs: 'none', sm: 'block' } }}>
            {email}
          </Typography>
          <Button
            color="inherit"
            startIcon={<LogoutIcon />}
            onClick={handleLogout}
          >
            Salir
          </Button>
        </Box>
      </Toolbar>
    </AppBar>
  )
}
