import React, {useEffect, useState} from "react";
import {Alert, Button, Card, Container, Form} from "react-bootstrap";
import "bootstrap/dist/css/bootstrap.min.css";
import CategoryItemModal from "./modal/CategoryItemModal";
import {useNavigate} from "react-router-dom";
import {getUser, postRequest} from "./Auth";

export const BudgetForm = () => {
    const [user, setUser] = useState("");
    const [budget, setBudget] = useState({
        name: "",
        author: "",
        categoryId: null,
        estimate: "",
        startDate: "",
        endDate: "",
    });
    const [estimateError, setEstimateError] = useState("");
    const [dateError, setDateError] = useState("");
    const [selectedCategory, setSelectedCategory] = useState(null);
    const navigate = useNavigate();

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    const handleChange = (e) => {
        const {name, value} = e.target;

        if (name === "estimate") {
            const numericValue = parseFloat(value);
            if (numericValue <= 0) {
                setEstimateError("Estimate must be greater than 0.");
            } else if (numericValue > 99999999) {
                setEstimateError("Estimate cannot exceed 99,999,999.");
            } else {
                setEstimateError("");
            }
        } else {

            if (name === "startDate" && budget.endDate && value > budget.endDate) {
                setDateError("Start date cannot be after end date.");
            } else if (name === "endDate" && budget.startDate && value < budget.startDate) {
                setDateError("End date cannot be before start date.");
            } else {
                setDateError("");
            }
        }

        setBudget({...budget, [name]: value});
    };

    const handleCategoryChange = (category) => {
        setBudget({...budget, categoryId: category.categoryId});
        setSelectedCategory(category);
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        if (estimateError || dateError) {
            return;
        }

        try {
            await postRequest("/api/budget", budget);
            navigate("/budget");
        } catch (error) {
            console.error("Error creating category", error);
            alert("Error creating category.");
        }
    };

    useEffect(() => {
        const fetchUser = async () => {
            const userData = await getUser();
            setUser(userData);
            setBudget((prevBudget) => ({
                ...prevBudget,
                author: userData,
            }));
        };

        fetchUser();
    }, []);

    return (
        <Container className="mt-4">
            <Card className="shadow-sm p-4">
                <h2 className="text-center mb-4">Create Budget</h2>
                <Form onSubmit={handleSubmit}>
                    <Form.Group controlId="budgetName" className="mb-3">
                        <Form.Label column={"lg"}>Name</Form.Label>
                        <Form.Control
                            type="text"
                            name="name"
                            value={budget.name}
                            onChange={handleChange}
                            required
                        />
                    </Form.Group>

                    <Form.Group controlId="budgetCategory" className="mb-3">
                        <Form.Label column={"lg"}>Category</Form.Label>
                        <div className="d-flex gap-2">
                            <CategoryItemModal onCategorySelect={handleCategoryChange}/>
                        </div>
                        {selectedCategory && (
                            <Card
                                className="mt-3 p-2 text-center"
                                style={{
                                    backgroundColor: selectedCategory.color || "#f8f9fa",
                                    fontWeight: "bold",
                                }}
                            >
                                <span className="fs-4 me-2">
                                    {convertToEmoji(selectedCategory.emojiUnicodeRepresentation)}
                                </span>
                                {selectedCategory.name}
                            </Card>
                        )}
                    </Form.Group>

                    <Form.Group controlId="budgetEstimate" className="mb-3">
                        <Form.Label column={"lg"}>Estimate</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            name="estimate"
                            value={budget.estimate}
                            onChange={handleChange}
                            required
                        />
                        {estimateError && <Alert variant="danger" className="mt-2">{estimateError}</Alert>}
                    </Form.Group>

                    <div className="d-flex gap-3">
                        <Form.Group controlId="budgetStartDate" className="mb-3 flex-fill">
                            <Form.Label column={"lg"}>Start Date</Form.Label>
                            <Form.Control
                                type="date"
                                name="startDate"
                                value={budget.startDate}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>

                        <Form.Group controlId="budgetEndDate" className="mb-3 flex-fill">
                            <Form.Label column={"lg"}>End Date</Form.Label>
                            <Form.Control
                                type="date"
                                name="endDate"
                                value={budget.endDate}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>
                    </div>
                    {dateError && <Alert variant="danger" className="mt-2">{dateError}</Alert>}

                    <Button variant="success" type="submit" className="w-100 mt-3">
                        Create Budget
                    </Button>
                </Form>
            </Card>
        </Container>
    );
};

export default BudgetForm;
