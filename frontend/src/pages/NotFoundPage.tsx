import { Box, Button, Typography } from '@mui/material'
import { useNavigate } from 'react-router-dom'

export function NotFoundPage() {
  const navigate = useNavigate()

  return (
    <Box textAlign="center" py={8}>
      <Typography variant="h3" color="primary" fontWeight={700}>
        404
      </Typography>
      <Typography variant="h6" gutterBottom>
        Página no encontrada
      </Typography>
      <Button variant="contained" sx={{ mt: 2 }} onClick={() => void navigate('/')}>
        Ir al dashboard
      </Button>
    </Box>
  )
}
