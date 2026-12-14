package org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps;

import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.TransferRequest;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.TransferResponse;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.backbone.Endpoint;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.backbone.requesters.CrudRequester;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.backbone.requesters.ValidatedCrudRequester;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.specs.RequestSpecs;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.specs.ResponseSpecs;

public class TransferStep {
	private String username;
	private String password;

	public TransferStep(String username, String password) {
		this.username = username;
		this.password = password;
	}

	public TransferResponse makeTransfer(TransferRequest transferRequest) {
				return new ValidatedCrudRequester<TransferResponse>(
				RequestSpecs.authAsUser(username, password),
				Endpoint.TRANSFER,
				ResponseSpecs.requestReturnsOK())
				.post(transferRequest);
	}

	public String makeInvalidTransfer(TransferRequest transferRequest) {
				return new CrudRequester(
				RequestSpecs.authAsUser(username, password),
				Endpoint.TRANSFER,
				ResponseSpecs.requestReturnsBadRequest())
				.post(transferRequest)
				.extract()
				.asString();
	}
}

