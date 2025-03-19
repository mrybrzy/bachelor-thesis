import React, {useState} from 'react';
import {Button, Form, Modal} from 'react-bootstrap';
import {getUser, postRequest} from "../Auth";

const ExpenseCreationModal = ({show, handleClose, handleSave, selectedBudgetId}) => {
    const [amount, setAmount] = useState('');
    const [description, setDescription] = useState('');


    const handleSubmit = async () => {
        if (!amount || amount <= 0) {
            alert('Amount must be greater than 0');
        }


        const newExpense = {
            userEmail: await getUser(),
            budgetId: selectedBudgetId,
            amount: parseFloat(amount),
            description: description || '',
        };

        const response = await postRequest('api/expense', newExpense);
        //if (response.ok) todo

        handleSave(newExpense);
        handleClose();
    };


    return (
        <Modal show={show} onHide={handleClose}>
            <Modal.Header closeButton>
                <Modal.Title>Create Expense</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <Form>
                    <Form.Group controlId="amount">
                        <Form.Label>Amount</Form.Label>
                        <Form.Control
                            type="number"
                            step="0.01"
                            value={amount}
                            onChange={(e) => setAmount(e.target.value)}
                            required
                        />
                    </Form.Group>
                    <Form.Group controlId="description" className="mt-3">
                        <Form.Label>Description (Optional)</Form.Label>
                        <Form.Control
                            type="text"
                            value={description}
                            onChange={(e) => setDescription(e.target.value)}
                        />
                        <Form.Text className="text-muted">
                            You can leave this field blank if there's no description.
                        </Form.Text>
                    </Form.Group>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick={handleClose}>Close</Button>
                <Button variant="primary" onClick={handleSubmit}>Save Expense</Button>
            </Modal.Footer>
        </Modal>
    );
};

export default ExpenseCreationModal;
