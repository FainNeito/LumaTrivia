# Independent trivia payouts

13b4e6a. A stats storage exception during round resolution must not cancel
the payout phase or prevent recording the next winner. Preserve winner order,
IP limits and exactly-once resolution. Test storage failure before implementation.
Do not retry financial operations. This is a possible failure path only.

## Review and evidence

A simulated SQLite write exception for the first of two winners escaped timeUp
and prevented settlement in the original implementation (one failure in 15 tests).
Handle exceptions per winner, logging the stats failure. Selection, IP checks,
deposit handling and command ordering remain outside the exception boundary.
No financial retry. The round remains closed on a repeated timeout.

JDK 21 and Gradle 8.10 clean test shadowJar passed all 51 tests with no skips.
Tests job 20261224-060556-VaultWind-84f8c080, triviared2.log and triviafinal.log.
Used the repository's default compile API. This does not establish the cause of
the reported rounds. Confirm production logs and balances before reimbursement.
This branch is local only. Do not stage its default development version.
