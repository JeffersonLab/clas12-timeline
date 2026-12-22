# Run Group C, Spring 2023, Pass 1

NOTE: for old notes on prescale trains, see [`rgc_su22.md`](rgc_su22.md).

We will use the `sidisdvcs` train.

Before anything, cross check the train and DST run lists:
```bash
for d in $(ls -d /mss/clas12/rg-c/production/spring23/pass1/*/dst); do echo "===== $d ====="; bin/qtl xtrain $d/train/sidisdvcs $d/recon; done
```

## Reheat

We must run reheating on RG-C data to get a more accurate measurement of the Beam Charge Asymmetry (BCA).

> [!IMPORTANT]
> You _must_ `coatjava` version 14.2.5 (or later), since [PR1451 is the primary fix for the BCA](https://github.com/JeffersonLab/coatjava/pull/1451).
> Version 14.2.5 was used in the most recent reheating.

1. make sure all data are on `/cache`; re-cache them if necessary:
    ```bash
    bin/qtl histogram -d rgc_sp23_sidisdvcs --check-cache --skimdir --focus-physics $(ls -d /cache/clas12/rg-c/production/spring23/pass1/*/dst/train/sidisdvcs)
    ```
2. run reheat (which will combine targets' data into a single dataset):
    ```bash
    bin/qtl reheat -m rollover -c 14.2.5 -d rgc_sp23_sidisdvcs -o /volatile/clas12/users/$LOGNAME/reheat/rgc_sp23_sidisdvcs --skimdir $(ls -d /cache/clas12/rg-c/production/spring23/pass1/*/dst/train/sidisdvcs)
    ```

## Run monitoring

> [!CAUTION]
> Check any run-dependent settings in `qa-physics/monitorRead.groovy`, such as beam energy.

> [!IMPORTANT]
> The new BCA timelines are not included with the usual `--focus-physics` option,
> since the "old" QADB timelines produced by `--focus-physics` will be
> deprecated, and BCA timelines from `--focus-physics` are not correct.
>
> New QADB timelines, including the new BCA timelines, are now produced by `--focus-qadb`,
> however, not all the old QADB timelines (`--focus-physics`) have been migrated
> to the new code (`--focus-qadb`) yet. For more details, see
> [QADB timeline code refactor notes](https://github.com/JeffersonLab/clas12-timeline/blob/d8a59315a5ce151ed7c92293d5f55dd2fbf6913d/doc/qadb_refactor.md).
>
> Until the refactor is complete, _both_ options must be used for RG-C.
>
> We also analyze trigger trains, as an additional cross check to the BCA from the scalers.

> [!NOTE]
> The _original_ Pass 1 QADB actually used the `sidisdvcs` skim files _as they are_,
> rather than the reheated files here; it's unlikely to make much of a difference, however.

1. With `--focus-qadb`, for the BCA timelines:
    ```bash
    bin/qtl histogram -d rgc_sp23_sidisdvcs --focus-qadb --check-charge --fast-runnum --submit --skimdir /volatile/clas12/users/$LOGNAME/reheat/rgc_sp23_sidisdvcs
    ```
2. With `--focus-physics`, for the rest of the (old) QADB timelines:
    ```bash
    bin/qtl histogram -d rgc_sp23_sidisdvcs --focus-physics --check-charge --fast-runnum --submit --skimdir /volatile/clas12/users/$LOGNAME/reheat/rgc_sp23_sidisdvcs
    ```
3. With `--focus-trig`, to analyze the trigger trains (_not_ the reheated data):
    ```bash
    bin/qtl histogram -d rgc_sp23_trig --focus-trig --fast-runnum --submit --skimdir /FIXME/need/trigger/trains/from/Nathan
    ```

## Double check that we have all the runs

> [!IMPORTANT]
> In case any runs disappeared from `/cache` while running monitoring, be sure to cross check the output
> runs with those from `/mss`

## Make timelines

Again, 2 commands are needed thanks to the ongoing QADB timelines refactor.

> [!IMPORTANT]
> Add `-p` for an appropriate publishing directory, such as `rgc/Spring2023/qa-physics`.

1. For the BCA timelines, including the trigger trains' histograms:
    ```bash
    bin/qtl analysis -d rgc_sp23_sidisdvcs -T outfiles/rgc_sp23_trig -t qadb -s rgc_sp23
    ```
2. For the rest of the QADB timelines:
    ```bash
    bin/qtl physics -d rgc_sp23_sidisdvcs -s rgc_sp23
    ```

## Update the BCADB

The BCA Database (BCADB) stores BCA values for analyzers. Update it:
- <https://code.jlab.org/hallb/clas12/bcadb>

# List of Runs
```
17482 ET
17483 ET
17484 C
17485 C
17486 C
17487 C
17490 ND3
17491 ND3
17492 ND3
17493 ND3
17494 ND3
17495 ND3
17496 ND3
17497 ND3
17498 ND3
17500 ND3
17501 ND3
17502 ND3
17504 ND3
17505 ND3
17506 ND3
17507 ND3
17508 ND3
17509 ND3
17510 ND3
17511 ND3
17512 ND3
17513 ND3
17514 CD2
17516 CD2
17517 CD2
17518 CD2
17520 CD2
17523 ND3
17524 ND3
17527 ND3
17529 ND3
17530 ND3
17535 ND3
17537 ND3
17538 ND3
17540 ND3
17541 ND3
17542 ND3
17544 ND3
17545 ND3
17546 ND3
17547 ND3
17548 ND3
17549 ND3
17550 ND3
17551 ND3
17552 ND3
17553 ND3
17554 ND3
17555 ND3
17556 ND3
17557 ND3
17558 ND3
17559 ND3
17560 ND3
17562 C
17565 C
17566 C
17567 C
17568 C
17569 C
17570 C
17575 NH3
17576 NH3
17577 NH3
17581 NH3
17583 NH3
17584 NH3
17585 NH3
17586 NH3
17587 NH3
17588 NH3
17589 NH3
17593 NH3
17594 NH3
17595 NH3
17596 NH3
17597 NH3
17598 NH3
17599 NH3
17600 NH3
17601 NH3
17602 NH3
17603 NH3
17604 NH3
17605 NH3
17606 NH3
17607 NH3
17608 NH3
17609 NH3
17610 NH3
17611 NH3
17617 NH3
17624 CH2
17625 CH2
17626 CH2
17627 CH2
17628 CH2
17629 CH2
17630 CH2
17631 CH2
17632 CH2
17633 CH2
17635 CH2
17636 CH2
17637 CH2
17638 CH2
17639 CH2
17640 CH2
17641 CH2
17642 CH2
17643 CH2
17644 CH2
17650 ND3
17651 ND3
17652 ND3
17653 ND3
17654 ND3
17655 ND3
17658 ND3
17659 ND3
17661 ND3
17662 ND3
17664 ND3
17665 ND3
17666 ND3
17667 ND3
17668 CD2
17669 CD2
17670 CD2
17671 CD2
17672 CD2
17673 CD2
17674 CD2
17675 CD2
17676 CD2
17678 ND3
17679 ND3
17681 ND3
17682 ND3
17683 ND3
17684 ND3
17685 ND3
17686 ND3
17687 ND3
17688 ND3
17689 ND3
17690 ND3
17691 ND3
17692 ND3
17693 ND3
17694 ND3
17695 ND3
17696 ND3
17697 ND3
17698 ND3
17699 ND3
17700 ND3
17701 ND3
17702 ND3
17704 ND3
17720 NH3
17721 NH3
17724 NH3
17725 NH3
17726 NH3
17727 NH3
17728 NH3
17729 NH3
17730 NH3
17732 NH3
17733 NH3
17734 NH3
17735 NH3
17737 NH3
17738 NH3
17740 NH3
17741 NH3
17742 C
17744 C
17745 C
17746 C
17747 C
17748 NH3
17750 NH3
17751 NH3
17752 NH3
17753 NH3
17754 NH3
17755 NH3
17756 NH3
17757 NH3
17758 NH3
17759 NH3
17760 NH3
17762 NH3
17763 ET
17764 ET
17765 ET
17766 ET
17767 ET
17768 ET
17769 NH3
17770 NH3
17771 NH3
17772 NH3
17773 NH3
17774 NH3
17775 NH3
17776 NH3
17777 NH3
17778 NH3
17780 ND3
17781 ND3
17782 ND3
17783 ND3
17784 ND3
17785 ND3
17786 ND3
17787 ND3
17788 ND3
17789 ND3
17790 ND3
17791 ND3
17792 ND3
17793 ND3
17794 ND3
17795 ND3
17796 ND3
17797 ND3
17798 ND3
17799 ND3
17800 ND3
17801 ND3
17802 ND3
17803 ND3
17804 ND3
17805 C
17806 C
17807 C
17808 C
17809 C
17810 C
17811 C
```
