package org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.deposit.positive;

import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.BaseTest;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.DepositRequest;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.DepositResponse;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.BoundaryValues;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.RandomData;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.DepositRequester;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateAccountByUserStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateUserByAdminStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.DepositStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.specs.RequestSpecs;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.specs.ResponseSpecs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.within;
import static org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.Generate.generate;

public class DepositParametrizedPositiveSeniorTests extends BaseTest {
	String username;
	String password;
	long accountId;
	static final double setBalance5000 = BoundaryValues.BALANCE_5000_00.getBoundaryValue();
	static final double setBalance4999and99 = BoundaryValues.BALANCE_4999_99.getBoundaryValue();
	static final double setAmount00and01 = BoundaryValues.BALANCE_0_01.getBoundaryValue();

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
				Arguments.of(randomDeposit.getBalance()),
				Arguments.of(setBalance5000),
				Arguments.of(setBalance4999and99),
				Arguments.of(setAmount00and01)
		);
	}

	@MethodSource("depositTest")
	@ParameterizedTest
	public void depositPositiveTests(double balance) {
		// сумма на счету до депозита
		DepositResponse[] accountsBeforeDeposit = new DepositStep(username, password).getAllAccountsOfCustomer();
		double balanceBeforeDeposit = Arrays.stream(accountsBeforeDeposit)
				.filter(accId -> accId.getId() == accountId)
				.findFirst()
				.orElseThrow()
				.getBalance();

		// депозит
		DepositRequest request = generate(
				DepositRequest.class,
				DepositRequest::setId, accountId,
				DepositRequest::setBalance, balance);

		DepositStep depositStep = new DepositStep(username, password);
		DepositResponse depositResponse = depositStep.addDeposit(request);

		//сверка сумм до и после в подтверждение произведённого депозита
		softly.assertThat(depositResponse
						.getBalance())
				.isCloseTo(balanceBeforeDeposit + balance, within(0.01));
	}
}
