import { Router } from 'express';
import { register, login } from '../controllers/authController';
import { authenticateToken, AuthRequest } from '../middleware/authMiddleware';

const router = Router();

// Public routes
router.post('/register', register);
router.post('/login', login);

// Protected test route to verify token
router.get('/me', authenticateToken, (req: AuthRequest, res) => {
    res.json({ message: 'User profile accessed', user: req.user });
});

export default router;
