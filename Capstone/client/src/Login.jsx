import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Container from "react-bootstrap/Container";
import Row from "react-bootstrap/Row";
import Col from "react-bootstrap/Col";
import Card from "react-bootstrap/Card";
import Form from "react-bootstrap/Form";
import Button from "react-bootstrap/Button";
import Alert from "react-bootstrap/Alert";

export default function Login() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);

    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        const trimmedUsername = username.trim();
        if (!trimmedUsername || !password) {
            setError("Please enter both your username and password.");
            return;
        }

        setSubmitting(true);
        try {
            const response = await fetch("/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                credentials: "include",
                body: JSON.stringify({
                    username: trimmedUsername,
                    password,
                }),
            });

            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(data.error || data.message || "Invalid username or password.");
            }


            sessionStorage.setItem("authenticatedUser", data.username);

            navigate("/dashboard", { replace: true });
        } catch (err) {
            setError(err.message || "Unable to sign in. Please try again.");
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <Container
            fluid
            className="d-flex align-items-center justify-content-center min-vh-100 bg-light"
        >
            <Row className="w-100 justify-content-center">
                <Col xs={12} sm={8} md={6} lg={4}>
                    <Card className="shadow-sm border-0">
                        <Card.Body className="p-4">
                            <h3 className="text-center mb-4">Sign In</h3>

                            {error && <Alert variant="danger">{error}</Alert>}

                            <Form onSubmit={handleSubmit}>
                                <Form.Group className="mb-3" controlId="loginUsername">
                                    <Form.Label>Username</Form.Label>
                                    <Form.Control
                                        type="text"
                                        name="username"
                                        autoComplete="username"
                                        placeholder="Enter username"
                                        value={username}
                                        onChange={(e) => setUsername(e.target.value)}
                                        required
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3" controlId="loginPassword">
                                    <div className="d-flex justify-content-between align-items-center">
                                        <Form.Label className="mb-1">Password</Form.Label>
                                        <Link
                                            to="/forgot-password"
                                            className="small text-decoration-none"
                                        >
                                            Forgot password?
                                        </Link>
                                    </div>
                                    <Form.Control
                                        type="password"
                                        name="password"
                                        autoComplete="current-password"
                                        placeholder="Enter password"
                                        value={password}
                                        onChange={(e) => setPassword(e.target.value)}
                                        required
                                    />
                                </Form.Group>

                                <Button
                                    variant="primary"
                                    type="submit"
                                    className="w-100"
                                    disabled={submitting}
                                >
                                    {submitting ? "Signing in..." : "Log In"}
                                </Button>
                            </Form>

                            <div className="text-center mt-3">
                <span className="text-muted small">
                  Don&apos;t have an account?{" "}
                </span>
                                <Link to="/signup" className="small text-decoration-none">
                                    Sign up
                                </Link>
                            </div>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </Container>
    );
}