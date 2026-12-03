package org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.deposit.negative;

import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.BaseTest;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.messages.AlertMessages;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.DepositRequest;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.DepositResponse;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.RandomData;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateAccountByUserStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateUserByAdminStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.DepositStep;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.Generate.generate;


public class DepositParametrizedAccountNegativeTests extends BaseTest {
	String username;
	String password;
	long accountId;
	static final String errorMessage = AlertMessages.Profile.UNAUTHORISED_ACCESS_TO_ACCOUNT.getMessage();
	static final long invalidAccountId = RandomData.getInvalidAccountId();

	@BeforeEach
	void setUp() {
		// создание пользователя
		CreateUserByAdminStep createUserByAdminStep = new CreateUserByAdminStep();
		createUserByAdminStep.createUserByAdmin();
		this.username = createUserByAdminStep.username;
		this.password = createUserByAdminStep.password;

		// создание счёта пользователя
		CreateAccountByUserStep createAccountByUserStep = new CreateAccountByUserStep(username, password);
		createAccountByUserStep.createAccountByUser();
		this.accountId = createAccountByUserStep.accountId;
	}

	public static Stream<Arguments> depositTest() {
		DepositRequest randomDeposit = generate(DepositRequest.class);
		return Stream.of(
				Arguments.of(invalidAccountId, randomDeposit.getBalance(), errorMessage),
				Arguments.of(invalidAccountId, randomDeposit.getBalance(), errorMessage)
		);
	}

	@MethodSource("depositTest")
	@ParameterizedTest
	public void depositIncorrectAccountNegativeTests(long id, double balance, String errMessage) {
		// сумма на счету до депозита
		DepositResponse[] accountsBeforeDeposit = new DepositStep(username, password).getAllAccountsOfCustomer();
		double balanceBeforeDeposit = Arrays.stream(accountsBeforeDeposit)
				.filter(accId -> accId.getId() == accountId)
				.findFirst()
				.orElseThrow()
				.getBalance();

		// попытка депозита
		DepositRequest request = generate(
				DepositRequest.class,
				DepositRequest::setId, invalidAccountId,
				DepositRequest::setBalance, balance);

		DepositStep depositStep = new DepositStep(username, password);

		//подтверждение того, что депозит не был произведён
		String errorInResponse = depositStep.addInvalidAccountDeposit(request);
		softly.assertThat(errMessage).isEqualTo(errorInResponse);

		//сверка неизменности суммы на счёте отправителя
		DepositResponse[] accountsAfterDeposit = new DepositStep(username, password).getAllAccountsOfCustomer();
		double balanceAfterDeposit = Arrays.stream(accountsAfterDeposit)
				.filter(accId -> accId.getId() == accountId)
				.findFirst()
				.orElseThrow()
				.getBalance();
		softly.assertThat(balanceBeforeDeposit).isEqualTo(balanceAfterDeposit);
	}
}
