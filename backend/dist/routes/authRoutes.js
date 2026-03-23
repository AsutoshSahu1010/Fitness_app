"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const express_1 = require("express");
const authController_1 = require("../controllers/authController");
const authMiddleware_1 = require("../middleware/authMiddleware");
const router = (0, express_1.Router)();
// Public routes
router.post('/register', authController_1.register);
router.post('/login', authController_1.login);
// Protected test route to verify token
router.get('/me', authMiddleware_1.authenticateToken, (req, res) => {
    res.json({ message: 'User profile accessed', user: req.user });
});
exports.default = router;
