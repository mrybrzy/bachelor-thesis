import React, {useState} from "react";
import {Button, Card, Container, Form} from "react-bootstrap";
import "bootstrap/dist/css/bootstrap.min.css";
import CategoryItemModal from "./modal/CategoryItemModal";
import axios from "axios";
import {useNavigate} from "react-router-dom";


export const BudgetForm = () => {
    const [budget, setBudget] = useState({
        name: "",
        author: localStorage.getItem("username"),
        categoryId: null,
        estimate: "",
        startDate: "",
        endDate: ""
    });
    const navigate = useNavigate();
    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };
    const [selectedCategory, setSelectedCategory] = useState(null);

    const handleChange = (e) => {
        const {name, value} = e.target;

        if (name === "estimate") {
            const numericValue = parseFloat(value);
            if (numericValue <= 0) {
                return;
            }
        }

        if (name === "startDate" && budget.endDate && value > budget.endDate) {
            alert("Start date cannot be after end date.");
            return;
        }

        if (name === "endDate" && budget.startDate && value < budget.startDate) {
            alert("End date cannot be before start date.");
            return;
        }

        setBudget({...budget, [name]: value});
    };


    const handleCategoryChange = (category) => {
        setBudget({...budget, categoryId: category.categoryId});
        setSelectedCategory(category);
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        const token = localStorage.getItem("token");
        console.log(token)
        console.log(budget)
        try {
            await axios.post("/api/budget", budget, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });
            navigate("/budget")
        } catch (error) {
            console.error("Error creating category", error);
            alert("Error creating category.");
        }
    };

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
                            <Card className="mt-3 p-2 text-center"
                                  style={{
                                      backgroundColor: selectedCategory.color || "#f8f9fa",
                                      fontWeight: "bold"
                                  }}>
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

                    <Button variant="success" type="submit" className="w-100 mt-3">
                        Create Budget
                    </Button>
                </Form>
            </Card>
        </Container>
    );
};

export default BudgetForm;
