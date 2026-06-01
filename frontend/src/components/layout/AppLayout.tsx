import { Box, Container, Toolbar } from '@mui/material'
import { Outlet } from 'react-router-dom'
import { useState } from 'react'
import { AppNavbar } from './AppNavbar'
import { AppSidebar, DesktopSidebar } from './AppSidebar'
import { DRAWER_WIDTH } from './constants'

export function AppLayout() {
  const [mobileOpen, setMobileOpen] = useState(false)

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <DesktopSidebar />
      <AppSidebar mobileOpen={mobileOpen} onClose={() => setMobileOpen(false)} />
      <Box
        sx={{
          flexGrow: 1,
          display: 'flex',
          flexDirection: 'column',
          width: { sm: `calc(100% - ${DRAWER_WIDTH}px)` },
          minWidth: 0,
        }}
      >
        <AppNavbar onMenuClick={() => setMobileOpen(true)} />
        <Box
          component="main"
          sx={{
            flexGrow: 1,
            p: { xs: 2, sm: 3 },
            width: '100%',
            boxSizing: 'border-box',
            overflowX: 'hidden',
          }}
        >
          <Toolbar />
          <Container maxWidth="lg" disableGutters sx={{ width: '100%' }}>
            <Outlet />
          </Container>
        </Box>
      </Box>
    </Box>
  )
}
