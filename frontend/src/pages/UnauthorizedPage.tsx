import { Box, Button, Typography } from '@mui/material'
import BlockIcon from '@mui/icons-material/Block'
import { useNavigate } from 'react-router-dom'

export function UnauthorizedPage() {
  const navigate = useNavigate()

  return (
    <Box textAlign="center" py={8}>
      <BlockIcon color="error" sx={{ fontSize: 64, mb: 2 }} />
      <Typography variant="h5" gutterBottom>
        Acceso no autorizado
      </Typography>
      <Typography color="text.secondary" mb={3}>
        Tu rol no tiene permiso para ver esta sección.
      </Typography>
      <Button variant="contained" onClick={() => void navigate('/')}>
        Volver al inicio
      </Button>
    </Box>
  )
}
